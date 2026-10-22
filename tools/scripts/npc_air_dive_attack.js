// Nashorn ES5 / CNPC ImmersiveBoss 1.20.1.
// 整段放在同一个 NPC 脚本页，启用 init / timer / meleeAttack / died。
// 设置阵营使 NPC 主动索敌玩家；关闭原生远程攻击。建议先在开阔处测试。
// 索敌后自动循环：回升 -> 绕圈 4 秒 -> 俯冲 -> 回升，无需右键交互。
// 飞行高度是世界坐标：进战时取 max(NPC 当前 Y, 玩家 Y + HEIGHT)，本场战斗保持。
var HEIGHT = 8;
var RADIUS = 7;
var ORBIT_SECONDS = 4;
var ORBIT_SPEED = 1.5;       // 步行速度倍率，负数反向绕圈
var DIVE_SECONDS = 0.8;
var RETURN_SECONDS = 1.2;
var DAMAGE = 6;              // 生命值，2 点 = 1 颗心
var HIT_RADIUS = 1.8;
var FLY_ANIMATION = null;   // 可填模型真实动画名，如 "fly"
var DIVE_ANIMATION = null;  // null 不主动切换冲刺动画
var DEBUG = true;
var TIMER = 32003;
var RESTORE_KEY = "ib_air_dive_restore_v1";

var api = Java.type("noppes.npcs.api.NpcAPI").Instance();
var reflection = Java.type("net.minecraftforge.fml.util.ObfuscationReflectionHelper");
var EntityClass = Java.type("net.minecraft.world.entity.Entity").class;
var gravityMethod = reflection.findMethod(EntityClass, "m_20242_",
    Java.type("java.lang.Boolean").TYPE);
var fallField = reflection.findField(EntityClass, "f_19789_");
var phase = "idle", targetId = null, flightY = 0;
var phaseStartedAt = 0, retries = 0, cooldownUntil = 0, hit = false;
var previous = null;

function gameTick(npc) {
    return Number(npc.getWorld().getTotalTime());
}

function debug(npc, text) {
    if (DEBUG) npc.say("[AirDive] " + text);
}

function noGravity(npc, enabled) {
    gravityMethod.invoke(npc.getMCEntity(),
        Java.to([Java.type("java.lang.Boolean").valueOf(enabled)], "java.lang.Object[]"));
}

function position(npc) {
    return { x: npc.getX(), y: npc.getY(), z: npc.getZ() };
}

function validTarget(target) {
    return target != null && target.isAlive() && target.typeOf(1);
}

function navigation(npc, type) {
    npc.getAi().setNavigationType(type); // 1 = 飞行
    npc.getMCEntity().updateAI = true;
    npc.updateClient();
}

function cleanup(npc) {
    if (npc.getStoreddata().has(RESTORE_KEY)) {
        // 先结束 dash，再恢复重力，避免 dash 的结束处理覆盖恢复结果。
        npc.stopDash();
        npc.stopOrbit();
        npc.setMotionX(0);
        npc.setMotionY(0);
        npc.setMotionZ(0);
        var saved = JSON.parse(String(npc.getStoreddata().get(RESTORE_KEY)));
        navigation(npc, saved.navigation);
        npc.getAi().setReturnsHome(saved.returnsHome);
        npc.getAi().setMovingType(saved.moving);
        npc.setPitch(saved.pitch);
        noGravity(npc, saved.noGravity);
        fallField.setFloat(npc.getMCEntity(), 0);
        npc.getStoreddata().remove(RESTORE_KEY);
    }
    phase = "idle";
    targetId = null;
    previous = null;
}

function beginCombat(npc, target) {
    var saved = {
        navigation: npc.getAi().getNavigationType(),
        moving: npc.getAi().getMovingType(),
        returnsHome: npc.getAi().getReturnsHome(),
        pitch: npc.getPitch(),
        noGravity: npc.getEntityNbt().getBoolean("NoGravity")
    };
    npc.getStoreddata().put(RESTORE_KEY, JSON.stringify(saved));
    npc.getAi().setReturnsHome(false);
    npc.getAi().setMovingType(0);
    navigation(npc, 1);
    noGravity(npc, true);
    targetId = String(target.getUUID());
    flightY = Math.max(npc.getY(), target.getY() + HEIGHT);
    retries = 0;
    debug(npc, "进入战斗，巡航高度 Y=" + flightY.toFixed(1));
    beginReturn(npc, target);
}

function beginReturn(npc, target) {
    npc.stopDash();
    npc.stopOrbit();
    npc.setPitch(0);
    var dx = npc.getX() - target.getX();
    var dz = npc.getZ() - target.getZ();
    var length = Math.sqrt(dx * dx + dz * dz);
    if (length < 0.1) { dx = 1; dz = 0; length = 1; }
    var destination = api.getIPos(target.getX() + dx / length * RADIUS,
        flightY, target.getZ() + dz / length * RADIUS);
    // IPos 为整方块坐标；空中巡航允许不到 1 格的高度误差。
    phase = "return";
    phaseStartedAt = gameTick(npc);
    var started = npc.startDashTo(destination, RETURN_SECONDS,
        true, "sineInOut", FLY_ANIMATION);
    if (!started) debug(npc, "回升未启动，将检查位置后重试");
}

function beginOrbit(npc, target) {
    npc.setPitch(0);
    npc.setMotionY(0);
    retries = 0;
    phase = "orbit";
    phaseStartedAt = gameTick(npc);
    if (startOrbitMotion(npc, target)) debug(npc, "空中绕圈，" + ORBIT_SECONDS + " 秒后自动俯冲");
}

function startOrbitMotion(npc, target) {
    var started = npc.startOrbit(ORBIT_SECONDS + 1, ORBIT_SPEED,
        RADIUS + 0.5, RADIUS - 0.5, target, FLY_ANIMATION);
    if (!started) { cleanup(npc); cooldownUntil = gameTick(npc) + 20; }
    return started;
}

function beginDive(npc, target) {
    npc.stopOrbit();
    previous = position(npc);
    hit = false;
    phase = "dive";
    phaseStartedAt = gameTick(npc);
    // 目标位置在启动时采样；玩家移动可以躲开，不会中途追踪拐弯。
    if (!npc.startDashTo(target, DIVE_SECONDS, true, "sineIn", DIVE_ANIMATION)) {
        beginReturn(npc, target);
    } else debug(npc, "俯冲！");
}

function checkHit(npc, target) {
    var now = position(npc);
    var from = previous == null ? now : previous;
    previous = now;
    if (hit) return;
    // 检查本 tick 移动线段，减少高速冲刺跨过玩家时漏判。
    var vx = now.x - from.x, vy = now.y - from.y, vz = now.z - from.z;
    var px = target.getX() - from.x;
    var py = target.getY() + target.getHeight() * 0.5 - (from.y + npc.getHeight() * 0.5);
    var pz = target.getZ() - from.z;
    var length2 = vx * vx + vy * vy + vz * vz;
    var t = length2 < 0.000001 ? 0 : Math.max(0, Math.min(1,
        (px * vx + py * vy + pz * vz) / length2));
    var dx = px - t * vx, dy = py - t * vy, dz = pz - t * vz;
    if (dx * dx + dy * dy + dz * dz <= HIT_RADIUS * HIT_RADIUS
        && npc.canSeeEntity(target)) {
        hit = true; // 伤害回调可能再次触发脚本，先设置命中标记。
        target.damage(DAMAGE, npc);
        debug(npc, "命中一次，伤害=" + DAMAGE);
    }
}

function init(e) {
    cleanup(e.npc); // 重载脚本/存档后恢复上次尚未结束的飞行设置。
    cooldownUntil = 0;
    // 此 CNPC 版本 timer(N) 每 N+1 tick 回调；0 表示每个游戏 tick。
    e.npc.getTimers().forceStart(TIMER, 0, true);
}

function timer(e) {
    if (e.id != TIMER) return;
    var npc = e.npc;
    if (!npc.isAlive()) { cleanup(npc); return; }
    var target = npc.getAttackTarget();
    if (!validTarget(target)) {
        if (phase != "idle") { cleanup(npc); debug(npc, "结束战斗"); }
        return;
    }
    if (phase != "idle" && String(target.getUUID()) != targetId) cleanup(npc);
    var now = gameTick(npc);
    if (now < cooldownUntil) return;
    if (phase == "idle") { beginCombat(npc, target); return; }
    noGravity(npc, true);
    fallField.setFloat(npc.getMCEntity(), 0);
    // 按世界 tick 计时，避免回调频率或绕圈提前结束让倒计时反复重置。
    var phaseTicks = Math.max(0, now - phaseStartedAt);

    if (phase == "orbit") {
        // Orbit 只控制 X/Z；垂直方向由脚本保持固定巡航高度。
        npc.setMotionY(Math.max(-0.25, Math.min(0.25, (flightY - npc.getY()) * 0.2)));
        if (phaseTicks >= Math.ceil(ORBIT_SECONDS * 20)) beginDive(npc, target);
        else if (!npc.isOrbiting()) startOrbitMotion(npc, target);
    } else if (phase == "dive") {
        checkHit(npc, target);
        if (hit || !npc.isDashing() || phaseTicks > Math.ceil(DIVE_SECONDS * 20) + 5) {
            debug(npc, hit ? "攻击结束，回升" : "俯冲结束/受阻，回升");
            beginReturn(npc, target);
        }
    } else if (phase == "return") {
        if (!npc.isDashing() || phaseTicks > Math.ceil(RETURN_SECONDS * 20) + 5) {
            if (Math.abs(npc.getY() - flightY) <= 1.1) beginOrbit(npc, target);
            else if (++retries <= 3) beginReturn(npc, target);
            else {
                debug(npc, "回升连续受阻，恢复设置，3 秒后重试");
                cleanup(npc);
                cooldownUntil = gameTick(npc) + 60;
            }
        }
    }
}

function meleeAttack(e) {
    // 俯冲由上面的距离判定负责伤害，避免再叠加原生近战伤害。
    if (phase != "idle") e.setCanceled(true);
}

function died(e) {
    cleanup(e.npc);
    e.npc.getTimers().stop(TIMER);
}
