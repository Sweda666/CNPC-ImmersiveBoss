package sweda.cnpc_immersiveboss.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import noppes.npcs.api.entity.ICustomNpc;
import noppes.npcs.api.entity.IEntity;
import noppes.npcs.entity.EntityNPCInterface;
import sweda.cnpc_immersiveboss.api.INpcTurnState;
import sweda.cnpc_immersiveboss.throwing.ThrowManager;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Server-side circular movement used by scripts such as a boss observe state. */
public final class NpcOrbitManager {
    public static final double DEFAULT_DURATION_SECONDS = 3.0D;
    /** Defaults are kept in the public parameter order (maximum, minimum).
     * They are normalized below, producing an effective 5..8 block range. */
    public static final double DEFAULT_MAX_DISTANCE = 5.0D;
    public static final double DEFAULT_MIN_DISTANCE = 8.0D;
    public static final int TICKS_PER_SECOND = 20;

    private static final double MIN_DISTANCE = 0.05D;
    private static final double RADIAL_CORRECTION = 0.6D;
    private static final Map<UUID, OrbitState> ACTIVE = new HashMap<>();

    private NpcOrbitManager() {}

    public static boolean start(ICustomNpc wrapper, Object duration,
                                Object speed, Object maxDistance,
                                Object minDistance, Object target,
                                Object animation) {
        EntityNPCInterface npc = getNpc(wrapper);
        if (npc == null || npc.level().isClientSide || npc.isRemoved() || !npc.isAlive()) {
            return false;
        }

        Entity orbitTarget = resolveTarget(npc, target);
        if (!validTarget(npc, orbitTarget)) {
            stop(npc);
            return false;
        }

        double seconds = numberOr(duration, DEFAULT_DURATION_SECONDS);
        double multiplier = speed == null
            ? (npc.getRandom().nextBoolean() ? 1.0D : -1.0D)
            : numberOr(speed, 0.0D);
        double firstDistance = numberOr(maxDistance, DEFAULT_MAX_DISTANCE);
        double secondDistance = numberOr(minDistance, DEFAULT_MIN_DISTANCE);
        if (!Double.isFinite(firstDistance) || !Double.isFinite(secondDistance)) {
            stop(npc);
            return false;
        }
        double minimumDistance = Math.max(MIN_DISTANCE,
            Math.min(firstDistance, secondDistance));
        double maximumDistance = Math.max(minimumDistance,
            Math.max(firstDistance, secondDistance));
        int durationTicks = (int) Math.ceil(Math.max(0.0D, seconds) * TICKS_PER_SECOND);
        if (durationTicks <= 0 || !Double.isFinite(multiplier)) {
            stop(npc);
            return false;
        }

        long now = npc.level().getGameTime();
        double dx = npc.getX() - orbitTarget.getX();
        double dz = npc.getZ() - orbitTarget.getZ();
        double currentDistance = Math.sqrt(dx * dx + dz * dz);
        double angle;
        if (currentDistance < MIN_DISTANCE) {
            angle = Math.toRadians(180.0D - npc.getYRot());
            dx = Math.cos(angle);
            dz = Math.sin(angle);
        } else {
            angle = Math.atan2(dz, dx);
        }

        stop(npc);
        NpcDashManager.stop(npc);
        OrbitState state = new OrbitState(npc, orbitTarget, minimumDistance,
            maximumDistance, multiplier,
            now + durationTicks, angle, animationName(npc, animation));
        ACTIVE.put(npc.getUUID(), state);
        ThrowManager.playAnimation(npc, state.animation);
        prepare(npc);
        return true;
    }

    public static boolean stop(ICustomNpc wrapper) {
        EntityNPCInterface npc = getNpc(wrapper);
        return npc != null && stop(npc);
    }

    public static boolean isOrbiting(ICustomNpc wrapper) {
        EntityNPCInterface npc = getNpc(wrapper);
        return state(npc) != null;
    }

    public static boolean isOrbiting(EntityNPCInterface npc) {
        return state(npc) != null;
    }

    public static boolean stop(EntityNPCInterface npc) {
        if (npc == null || npc.level().isClientSide) return false;
        OrbitState state = ACTIVE.remove(npc.getUUID());
        if (state == null) return false;
        finish(state);
        return true;
    }

    /** Runs after AI controls and again before travel; ordinary scripts still tick. */
    public static void prepare(EntityNPCInterface npc) {
        OrbitState state = state(npc);
        if (state == null) return;
        if (npc.isRemoved() || !npc.isAlive() || !validTarget(npc, state.target)) {
            stop(npc);
            return;
        }
        long now = npc.level().getGameTime();
        if (now >= state.endTick) {
            if (ACTIVE.remove(npc.getUUID(), state)) finish(state);
            return;
        }
        npc.getNavigation().stop();
        npc.zza = npc.xxa = npc.yya = 0.0F;
        npc.setJumping(false);
        tick(state);
    }

    /** Reasserts the orbit heading instead of applying ordinary AI turn limits. */
    public static boolean applyFacing(EntityNPCInterface npc) {
        OrbitState state = state(npc);
        if (state == null) return false;
        lockRotation(state);
        return true;
    }

    private static OrbitState state(EntityNPCInterface npc) {
        return npc == null || npc.level().isClientSide ? null : ACTIVE.get(npc.getUUID());
    }

    private static void finish(OrbitState state) {
        EntityNPCInterface npc = state.npc;
        npc.setDeltaMovement(0.0D, npc.getDeltaMovement().y, 0.0D);
        npc.hasImpulse = true;
        if (npc instanceof INpcTurnState turnState) turnState.cnpc_immersiveboss$clearTurnState();
        ThrowManager.clearAnimationIf(npc, state.animation);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Iterator<Map.Entry<UUID, OrbitState>> iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            OrbitState state = iterator.next().getValue();
            EntityNPCInterface npc = state.npc;
            long now = npc.level().getGameTime();
            if (npc.isRemoved() || !npc.isAlive() || npc.level().isClientSide
                || !validTarget(npc, state.target) || now >= state.endTick) {
                iterator.remove();
                finish(state);
                continue;
            }
            prepare(npc);
        }
    }

    private static void tick(OrbitState state) {
        EntityNPCInterface npc = state.npc;
        long now = npc.level().getGameTime();
        if (state.lastTick == now) return;
        state.lastTick = now;
        Entity target = state.target;
        double dx = npc.getX() - target.getX();
        double dz = npc.getZ() - target.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < MIN_DISTANCE) {
            double fallbackDistance = (state.minimumDistance + state.maximumDistance) * 0.5D;
            dx = Math.cos(state.angle) * fallbackDistance;
            dz = Math.sin(state.angle) * fallbackDistance;
            distance = fallbackDistance;
        }

        double radialX = dx / distance;
        double radialZ = dz / distance;
        double tangentX = -radialZ;
        double tangentZ = radialX;
        double baseSpeed = Math.max(0.0D, npc.getSpeed());
        double signedSpeed = baseSpeed * state.speedMultiplier;
        double radialError = distance < state.minimumDistance
            ? state.minimumDistance - distance
            : distance > state.maximumDistance
                ? state.maximumDistance - distance
                : 0.0D;
        // Give boundary correction enough authority to reach the requested
        // range during a short observe window.  Inside the range radialError
        // is zero, so the orbit preserves the current distance exactly.
        double radialLimit = Math.max(Math.abs(signedSpeed), baseSpeed) * 2.0D;
        double radialSpeed = Mth.clamp(radialError * RADIAL_CORRECTION,
            -radialLimit, radialLimit);
        double vx = tangentX * signedSpeed + radialX * radialSpeed;
        double vz = tangentZ * signedSpeed + radialZ * radialSpeed;
        Vec3 current = npc.getDeltaMovement();
        npc.setDeltaMovement(vx, current.y, vz);
        npc.hasImpulse = true;

        // The body follows the tangential travel direction while the head and
        // line of sight stay on the target.
        double travelSign = state.speedMultiplier < 0.0D ? -1.0D : 1.0D;
        float bodyYaw = (float) (Math.toDegrees(Math.atan2(
            -(tangentX * travelSign), tangentZ * travelSign)));
        float headYaw = (float) (Math.toDegrees(Math.atan2(-(target.getX() - npc.getX()),
            target.getZ() - npc.getZ())));
        state.bodyYaw = Mth.wrapDegrees(bodyYaw);
        state.headYaw = Mth.wrapDegrees(headYaw);
        lockRotation(state);
        state.angle = Math.atan2(dz, dx);
    }

    private static void lockRotation(OrbitState state) {
        EntityNPCInterface npc = state.npc;
        NpcTurnSpeedManager.runInternalRotation(() -> {
            npc.setYRot(state.bodyYaw);
            npc.yBodyRot = state.bodyYaw;
            npc.yHeadRot = state.headYaw;
            npc.yRotO = npc.getYRot();
            npc.yBodyRotO = npc.yBodyRot;
            npc.yHeadRotO = npc.yHeadRot;
        });
        if (npc instanceof INpcTurnState turnState) {
            turnState.cnpc_immersiveboss$clearTurnState();
            turnState.cnpc_immersiveboss$initializeTurnState(state.bodyYaw, state.bodyYaw, state.headYaw);
        }
    }

    private static Entity resolveTarget(EntityNPCInterface npc, Object value) {
        if (value == null) return npc.getTarget();
        if (value instanceof IEntity entity) return entity.getMCEntity();
        if (value instanceof Entity entity) return entity;
        return null;
    }

    private static boolean validTarget(EntityNPCInterface npc, Entity target) {
        return target != null && target != npc && target.isAlive()
            && target.level() == npc.level();
    }

    private static String animationName(EntityNPCInterface npc, Object value) {
        if (value != null && !String.valueOf(value).trim().isEmpty()) {
            return String.valueOf(value).trim();
        }
        try {
            if (npc.display instanceof com.goodbird.cnpcgeckoaddon.mixin.IDataDisplay data
                && data.hasCustomModel() && data.getCustomModelData() != null) {
                String walk = data.getCustomModelData().getWalkAnim();
                if (walk != null && !walk.trim().isEmpty()) return walk.trim();
            }
        } catch (RuntimeException ignored) {
            // A non-Gecko NPC simply has no model walk animation to override.
        }
        return "walk";
    }

    private static double numberOr(Object value, double fallback) {
        if (value instanceof Number number && Double.isFinite(number.doubleValue())) {
            return number.doubleValue();
        }
        return fallback;
    }

    private static EntityNPCInterface getNpc(ICustomNpc wrapper) {
        return wrapper != null && wrapper.getMCEntity() instanceof EntityNPCInterface npc ? npc : null;
    }

    private static final class OrbitState {
        private final EntityNPCInterface npc;
        private final Entity target;
        private final double minimumDistance;
        private final double maximumDistance;
        private final double speedMultiplier;
        private final long endTick;
        private double angle;
        private float bodyYaw, headYaw;
        private final String animation;
        private long lastTick = Long.MIN_VALUE;

        private OrbitState(EntityNPCInterface npc, Entity target,
                           double minimumDistance, double maximumDistance,
                           double speedMultiplier, long endTick, double angle,
                           String animation) {
            this.npc = npc;
            this.target = target;
            this.minimumDistance = minimumDistance;
            this.maximumDistance = maximumDistance;
            this.speedMultiplier = speedMultiplier;
            this.endTick = endTick;
            this.angle = angle;
            this.animation = animation;
        }
    }
}
