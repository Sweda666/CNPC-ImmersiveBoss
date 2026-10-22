package sweda.cnpc_immersiveboss.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import noppes.npcs.api.IPos;
import noppes.npcs.api.entity.ICustomNpc;
import noppes.npcs.api.entity.IEntity;
import noppes.npcs.entity.EntityNPCInterface;
import sweda.cnpc_immersiveboss.api.INpcTurnState;
import sweda.cnpc_immersiveboss.throwing.ThrowManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Collision-aware dash movement. Ordinary entity ticks still run CNPC scripts. */
public final class NpcDashManager {
    private static final double POSITION_EPSILON = 1.0E-6D;
    private static final double ARRIVAL_EPSILON = 0.01D;
    private static final int BLOCKED_TICKS = 4;
    private static final Map<UUID, DashState> ACTIVE = new HashMap<>();

    private NpcDashManager() {}

    /**
     * Speed is average blocks/second. Entity targets are sampled once, not tracked.
     * Validate everything before replacing a previous dash or orbit.
     */
    public static boolean start(ICustomNpc wrapper, Object target, Object duration,
                                Object speed, Object threeDimensional,
                                Object curve, Object animation) {
        return startInternal(wrapper, target, duration, speed,
            threeDimensional, curve, animation, false);
    }

    public static boolean startTo(ICustomNpc wrapper, Object target, Object duration,
                                  Object threeDimensional, Object curve,
                                  Object animation) {
        return startInternal(wrapper, target, duration, null,
            threeDimensional, curve, animation, true);
    }

    private static boolean startInternal(ICustomNpc wrapper, Object target, Object duration,
                                          Object speed, Object threeDimensional,
                                          Object curve, Object animation, boolean toPosition) {
        EntityNPCInterface npc = getNpc(wrapper);
        if (!validNpc(npc) || npc.isPassenger()) return false;
        Double seconds = finiteNumber(duration);
        Boolean threeD = threeDimensional == null ? Boolean.FALSE
            : threeDimensional instanceof Boolean value ? value : null;
        DashCurve movementCurve = DashCurve.parse(curve);
        if (seconds == null || seconds <= 0.0D
            || seconds * 20.0D > Integer.MAX_VALUE || threeD == null
            || movementCurve == null || !finite(npc.position())
            || !Float.isFinite(npc.getYRot()) || !Float.isFinite(npc.getXRot())) return false;
        if (animation != null && (!(animation instanceof CharSequence)
            || animation.toString().length() > 512)) return false;

        Vec3 destination = resolvePosition(npc, target);
        if ((target != null && destination == null) || (toPosition && target == null)) return false;
        Vec3 delta = destination == null ? Vec3.ZERO : destination.subtract(npc.position());
        if (!threeD) delta = new Vec3(delta.x, 0.0D, delta.z);
        double distance = delta.length();
        if (!Double.isFinite(distance) || (toPosition && distance <= ARRIVAL_EPSILON)) return false;
        Vec3 direction = distance > POSITION_EPSILON ? delta.scale(1.0D / distance)
            : currentDirection(npc, threeD);
        Double blocksPerSecond;
        if (toPosition) blocksPerSecond = distance / seconds;
        else blocksPerSecond = finiteNumber(speed);
        if (blocksPerSecond == null || blocksPerSecond <= 0.0D
            || !Double.isFinite(blocksPerSecond * seconds)) return false;

        stop(npc);
        NpcOrbitManager.stop(npc);
        DashState state = new DashState(npc, direction, toPosition ? destination : null,
            seconds * 20.0D, blocksPerSecond * seconds, threeD, movementCurve,
            animation == null ? null : animation.toString().trim());
        ACTIVE.put(npc.getUUID(), state);
        prepare(npc);
        if (state.animation != null && !state.animation.isEmpty()) {
            ThrowManager.playAnimation(npc, state.animation);
        }
        return true;
    }

    public static boolean stop(ICustomNpc wrapper) {
        return stop(getNpc(wrapper));
    }

    public static boolean stop(EntityNPCInterface npc) {
        if (npc == null || npc.level().isClientSide) return false;
        DashState state = ACTIVE.remove(npc.getUUID());
        if (state == null) return false;
        finish(state);
        return true;
    }

    public static boolean isDashing(ICustomNpc wrapper) {
        return isDashing(getNpc(wrapper));
    }

    public static boolean isDashing(EntityNPCInterface npc) {
        return state(npc) != null;
    }

    /** Called before vanilla travel/AI and from the Forge tick fallback. */
    public static void prepare(EntityNPCInterface npc) {
        DashState state = state(npc);
        if (state == null) return;
        npc.getNavigation().stop();
        npc.zza = npc.xxa = npc.yya = 0.0F;
        npc.setJumping(false);
        clearVelocity(state);
        if (state.threeDimensional) npc.setNoGravity(true);
        lockRotation(state);
    }

    /** Reasserts facing after AI without changing the NPC's configured turn limit. */
    public static boolean applyFacing(EntityNPCInterface npc) {
        DashState state = state(npc);
        if (state == null) return false;
        lockRotation(state);
        return true;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        // Copy states: block callbacks/scripts may start or stop movement while
        // Entity.move runs. Never mutate through an iterator across callbacks.
        for (DashState state : ACTIVE.values().toArray(DashState[]::new)) {
            if (ACTIVE.get(state.npc.getUUID()) != state) continue;
            if (!validNpc(state.npc) || state.npc.level() != state.level
                || state.npc.isPassenger() || !state.level.hasChunkAt(state.npc.blockPosition())) {
                if (ACTIVE.remove(state.npc.getUUID(), state)) finish(state);
                continue;
            }
            if (event.phase == TickEvent.Phase.START) prepare(state.npc);
            else tick(state);
        }
    }

    private static void tick(DashState state) {
        EntityNPCInterface npc = state.npc;
        long now = state.level.getGameTime();
        if (state.lastTick == now) return;
        state.lastTick = now;
        prepare(npc);
        if (state.animation != null && !state.animation.isEmpty()) {
            ThrowManager.ensureAnimation(npc, state.animation);
        }
        // A fractional final tick is clamped to 1. Duration is measured from
        // actual movement ticks, so starting inside a script has no extra delay.
        double progress = Math.min(1.0D, ++state.elapsedTicks / state.durationTicks);
        double length = state.plannedDistance
            * (state.curve.progress(progress) - state.curve.progress(state.previousProgress));
        state.previousProgress = progress;
        if (state.destination != null) {
            Vec3 remaining = state.destination.subtract(npc.position());
            if (!state.threeDimensional) remaining = new Vec3(remaining.x, 0.0D, remaining.z);
            double alongDirection = remaining.dot(state.direction);
            if (remaining.length() <= ARRIVAL_EPSILON || alongDirection <= 0.0D) {
                if (ACTIVE.remove(npc.getUUID(), state)) finish(state);
                return;
            }
            length = Math.min(length, alongDirection);
        }

        Vec3 before = npc.position();
        npc.move(MoverType.SELF, state.direction.scale(length));
        if (ACTIVE.get(npc.getUUID()) != state) return;
        double movedForward = npc.position().subtract(before).dot(state.direction);
        // Tiny easing-in steps are not counted as obstruction.
        if (length >= 0.005D && movedForward < length * 0.05D) state.blockedTicks++;
        else state.blockedTicks = 0;
        clearVelocity(state);
        lockRotation(state);
        npc.hasImpulse = true;

        Vec3 remaining = state.destination == null ? null : state.destination.subtract(npc.position());
        if (remaining != null && !state.threeDimensional) remaining = new Vec3(remaining.x, 0.0D, remaining.z);
        if (progress >= 1.0D || state.blockedTicks >= BLOCKED_TICKS
            || (remaining != null && remaining.length() <= ARRIVAL_EPSILON)) {
            if (ACTIVE.remove(npc.getUUID(), state)) finish(state);
        }
    }

    private static void finish(DashState state) {
        clearVelocity(state);
        state.npc.hasImpulse = true;
        if (state.threeDimensional) state.npc.setNoGravity(state.previousNoGravity);
        if (state.npc instanceof INpcTurnState turnState) turnState.cnpc_immersiveboss$clearTurnState();
        if (state.animation != null && !state.animation.isEmpty()) {
            ThrowManager.clearAnimationIf(state.npc, state.animation);
        }
    }

    private static void clearVelocity(DashState state) {
        Vec3 current = state.npc.getDeltaMovement();
        state.npc.setDeltaMovement(0.0D, state.threeDimensional ? 0.0D : current.y, 0.0D);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (DashState state : ACTIVE.values().toArray(DashState[]::new)) {
            ACTIVE.remove(state.npc.getUUID());
            finish(state);
        }
        ACTIVE.clear();
    }

    private static Vec3 resolvePosition(EntityNPCInterface npc, Object target) {
        if (target instanceof IEntity entity) target = entity.getMCEntity();
        if (target instanceof Entity entity) {
            return entity.level() == npc.level() && !entity.isRemoved() && finite(entity.position())
                ? entity.position() : null;
        }
        if (target instanceof IPos pos) return new Vec3(pos.getX(), pos.getY(), pos.getZ());
        return null;
    }

    private static boolean finite(Vec3 pos) {
        return Double.isFinite(pos.x) && Double.isFinite(pos.y) && Double.isFinite(pos.z);
    }

    private static Vec3 currentDirection(EntityNPCInterface npc, boolean threeD) {
        double yaw = Math.toRadians(npc.getYRot());
        double pitch = threeD ? Math.toRadians(npc.getXRot()) : 0.0D;
        return new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch),
            Math.cos(yaw) * Math.cos(pitch));
    }

    private static void lockRotation(DashState state) {
        EntityNPCInterface npc = state.npc;
        NpcTurnSpeedManager.runInternalRotation(() -> {
            npc.setYRot(state.yaw);
            npc.yBodyRot = npc.yHeadRot = state.yaw;
            npc.yRotO = npc.yBodyRotO = npc.yHeadRotO = state.yaw;
        });
        if (state.threeDimensional) {
            npc.setXRot(state.pitch);
            npc.xRotO = state.pitch;
        }
        if (npc instanceof INpcTurnState turnState) {
            turnState.cnpc_immersiveboss$clearTurnState();
            turnState.cnpc_immersiveboss$initializeTurnState(state.yaw, state.yaw, state.yaw);
        }
    }

    private static boolean validNpc(EntityNPCInterface npc) {
        return npc != null && !npc.level().isClientSide && !npc.isRemoved() && npc.isAlive();
    }

    private static DashState state(EntityNPCInterface npc) {
        return npc == null || npc.level().isClientSide ? null : ACTIVE.get(npc.getUUID());
    }

    private static Double finiteNumber(Object value) {
        if (!(value instanceof Number number)) return null;
        return Double.isFinite(number.doubleValue()) ? number.doubleValue() : null;
    }

    private static EntityNPCInterface getNpc(ICustomNpc wrapper) {
        return wrapper != null && wrapper.getMCEntity() instanceof EntityNPCInterface npc ? npc : null;
    }

    private static final class DashState {
        final EntityNPCInterface npc;
        final Level level;
        final Vec3 direction, destination;
        final double durationTicks, plannedDistance;
        final boolean threeDimensional, previousNoGravity;
        final float yaw, pitch;
        final DashCurve curve;
        final String animation;
        long lastTick = Long.MIN_VALUE;
        int elapsedTicks, blockedTicks;
        double previousProgress;

        DashState(EntityNPCInterface npc, Vec3 direction, Vec3 destination,
                  double durationTicks, double plannedDistance, boolean threeDimensional,
                  DashCurve curve, String animation) {
            this.npc = npc;
            this.level = npc.level();
            this.direction = direction;
            this.destination = destination;
            this.durationTicks = durationTicks;
            this.plannedDistance = plannedDistance;
            this.threeDimensional = threeDimensional;
            this.previousNoGravity = npc.isNoGravity();
            this.yaw = direction.horizontalDistanceSqr() < POSITION_EPSILON
                ? npc.getYRot() : Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-direction.x, direction.z)));
            this.pitch = (float) Math.toDegrees(Math.asin(-Math.max(-1.0D, Math.min(1.0D, direction.y))));
            this.curve = curve;
            this.animation = animation;
        }
    }
}
