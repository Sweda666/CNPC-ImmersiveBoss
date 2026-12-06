package sweda.cnpc_immersiveboss.mixin;

import noppes.npcs.api.entity.ICustomNpc;
import noppes.npcs.api.wrapper.NPCWrapper;
import net.minecraft.world.entity.Entity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sweda.cnpc_immersiveboss.api.HitboxDamageCallback;
import sweda.cnpc_immersiveboss.api.IHitboxDamageNpc;
import sweda.cnpc_immersiveboss.api.ImmersiveBossAPI;
import sweda.cnpc_immersiveboss.api.INpcTurnControl;
import sweda.cnpc_immersiveboss.api.IOrbitNpc;
import sweda.cnpc_immersiveboss.api.IDashNpc;
import sweda.cnpc_immersiveboss.api.IThrowNpc;
import sweda.cnpc_immersiveboss.entity.NpcTurnSpeedManager;

/** Adds ImmersiveBoss script shortcuts directly to {@code e.npc}. */
@Mixin(value = NPCWrapper.class, remap = false)
public abstract class MixinNPCWrapper implements IHitboxDamageNpc, INpcTurnControl, IThrowNpc, IOrbitNpc, IDashNpc,
        sweda.cnpc_immersiveboss.api.IEffectNpc {

    @Unique
    private boolean cnpc_immersiveboss$restoreRotationAfterSet;

    @Unique
    private float cnpc_immersiveboss$rotationBeforeSet;

    @Unique
    private float cnpc_immersiveboss$bodyRotationBeforeSet;

    @Unique
    private float cnpc_immersiveboss$headRotationBeforeSet;

    @Unique
    private ICustomNpc cnpc_immersiveboss$self() {
        return (ICustomNpc) (Object) this;
    }

    @Override
    public long spawnEffect(String model, String animation, double x, double y, double z,
                            float rotation, float pitch, int duration,
                            int repeatDelay, Object onCollision) {
        ICustomNpc wrapper = cnpc_immersiveboss$self();
        if (!(wrapper.getMCEntity() instanceof EntityNPCInterface anchor)) return -1L;
        return sweda.cnpc_immersiveboss.entity.ImmersiveEffectAPI.spawnFromNpc(anchor,
            anchor, model, animation, x, y, z, rotation, pitch, duration, repeatDelay, onCollision);
    }

    @Override
    public long spawnEffect(noppes.npcs.api.entity.IEntity owner, String model, String animation,
                            double x, double y, double z, float rotation, float pitch,
                            int duration, int repeatDelay, Object onCollision) {
        ICustomNpc wrapper = cnpc_immersiveboss$self();
        if (!(wrapper.getMCEntity() instanceof EntityNPCInterface anchor)) return -1L;
        Entity ownerEntity = owner == null ? null : owner.getMCEntity();
        return sweda.cnpc_immersiveboss.entity.ImmersiveEffectAPI.spawnFromNpc(anchor,
            ownerEntity, model, animation, x, y, z, rotation, pitch, duration, repeatDelay, onCollision);
    }

    @Override
    public long spawnEffect(String model, String animation, double x, double y, double z,
                            int duration, int repeatDelay, Object onCollision) {
        ICustomNpc wrapper = cnpc_immersiveboss$self();
        if (!(wrapper.getMCEntity() instanceof EntityNPCInterface anchor)) return -1L;
        return sweda.cnpc_immersiveboss.entity.ImmersiveEffectAPI.spawnFromNpc(anchor,
            anchor, model, animation, x, y, z, duration, repeatDelay, onCollision);
    }

    @Override
    public long spawnEffect(noppes.npcs.api.entity.IEntity owner, String model, String animation,
                            double x, double y, double z, int duration,
                            int repeatDelay, Object onCollision) {
        ICustomNpc wrapper = cnpc_immersiveboss$self();
        if (!(wrapper.getMCEntity() instanceof EntityNPCInterface anchor)) return -1L;
        Entity ownerEntity = owner == null ? null : owner.getMCEntity();
        return sweda.cnpc_immersiveboss.entity.ImmersiveEffectAPI.spawnFromNpc(anchor,
            ownerEntity, model, animation, x, y, z, duration, repeatDelay, onCollision);
    }

    @Inject(method = "setRotation", at = @At("HEAD"), remap = false, require = 0)
    private void cnpc_immersiveboss$deferLimitedRotation(float rotation, CallbackInfo ci) {
        ICustomNpc wrapper = cnpc_immersiveboss$self();
        if (!(wrapper.getMCEntity() instanceof EntityNPCInterface npc)
            || !NpcTurnSpeedManager.shouldDeferRotation(npc, rotation)) {
            cnpc_immersiveboss$restoreRotationAfterSet = false;
            return;
        }

        cnpc_immersiveboss$rotationBeforeSet = npc.getYRot();
        cnpc_immersiveboss$bodyRotationBeforeSet = npc.yBodyRot;
        cnpc_immersiveboss$headRotationBeforeSet = npc.yHeadRot;
        cnpc_immersiveboss$restoreRotationAfterSet = true;
    }

    @Inject(method = "setRotation", at = @At("RETURN"), remap = false, require = 0)
    private void cnpc_immersiveboss$restoreLimitedRotation(float rotation, CallbackInfo ci) {
        if (!cnpc_immersiveboss$restoreRotationAfterSet) return;
        cnpc_immersiveboss$restoreRotationAfterSet = false;

        ICustomNpc wrapper = cnpc_immersiveboss$self();
        if (!(wrapper.getMCEntity() instanceof EntityNPCInterface npc)) return;
        NpcTurnSpeedManager.runInternalRotation(() -> {
            npc.setYRot(cnpc_immersiveboss$rotationBeforeSet);
            npc.yBodyRot = cnpc_immersiveboss$bodyRotationBeforeSet;
            npc.yHeadRot = cnpc_immersiveboss$headRotationBeforeSet;
        });
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        HitboxDamageCallback callback) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, callback);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, HitboxDamageCallback callback) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks, callback);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, float damage) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks, damage);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, float damage,
                                        HitboxDamageCallback callback) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks,
            damage, callback);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, float damage, int repeatCount) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks,
            damage, repeatCount);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, float damage, int repeatCount,
                                        HitboxDamageCallback callback) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks,
            damage, repeatCount, callback);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, float damage, int repeatCount,
                                        int repeatIntervalTicks) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks,
            damage, repeatCount, repeatIntervalTicks);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, float damage, int repeatCount,
                                        int repeatIntervalTicks,
                                        HitboxDamageCallback callback) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks,
            damage, repeatCount, repeatIntervalTicks, callback);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, float damage, int repeatCount,
                                        int repeatIntervalTicks, int maxTargets) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks,
            damage, repeatCount, repeatIntervalTicks, maxTargets);
    }

    @Override
    public boolean activateHitboxDamage(String hitboxName, int startDelayTicks,
                                        int durationTicks, float damage, int repeatCount,
                                        int repeatIntervalTicks, int maxTargets,
                                        HitboxDamageCallback callback) {
        return ImmersiveBossAPI.activateHitboxDamage(
            cnpc_immersiveboss$self(), hitboxName, startDelayTicks, durationTicks,
            damage, repeatCount, repeatIntervalTicks, maxTargets, callback);
    }

    @Override
    public boolean cancelHitboxDamageWindow(String hitboxName) {
        return ImmersiveBossAPI.cancelHitboxDamageWindow(
            cnpc_immersiveboss$self(), hitboxName);
    }

    @Override
    public int cancelAllHitboxDamageWindows() {
        return ImmersiveBossAPI.cancelAllHitboxDamageWindows(cnpc_immersiveboss$self());
    }

    @Override
    public boolean isHitboxDamageWindowActive(String hitboxName) {
        return ImmersiveBossAPI.isHitboxDamageWindowActive(
            cnpc_immersiveboss$self(), hitboxName);
    }

    @Override
    public int getHitboxDamageWindowRemainingTicks(String hitboxName) {
        return ImmersiveBossAPI.getHitboxDamageWindowRemainingTicks(
            cnpc_immersiveboss$self(), hitboxName);
    }

    @Override
    public String[] getActiveHitboxDamageWindows() {
        return ImmersiveBossAPI.getActiveHitboxDamageWindows(cnpc_immersiveboss$self());
    }

    @Override
    public boolean setTurnSpeedLimit(float degreesPerTick) {
        return ImmersiveBossAPI.setTurnSpeedLimit(
            cnpc_immersiveboss$self(), degreesPerTick);
    }

    @Override
    public float getTurnSpeedLimit() {
        return ImmersiveBossAPI.getTurnSpeedLimit(cnpc_immersiveboss$self());
    }

    @Override
    public boolean hasTurnSpeedLimit() {
        return ImmersiveBossAPI.hasTurnSpeedLimit(cnpc_immersiveboss$self());
    }

    @Override
    public boolean setTurnSpeedLimitEnabled(boolean enabled) {
        return ImmersiveBossAPI.setTurnSpeedLimitEnabled(
            cnpc_immersiveboss$self(), enabled);
    }

    @Override
    public boolean clearTurnSpeedLimit() {
        return ImmersiveBossAPI.clearTurnSpeedLimit(cnpc_immersiveboss$self());
    }

    @Override
    public float getMinimumNavigationSpeedScale() {
        return ImmersiveBossAPI.getMinimumNavigationSpeedScale(
            cnpc_immersiveboss$self());
    }

    @Override
    public boolean setMinimumNavigationSpeedScale(float scale) {
        return ImmersiveBossAPI.setMinimumNavigationSpeedScale(
            cnpc_immersiveboss$self(), scale);
    }

    @Override
    public void setRotationImmediate(float rotation) {
        ImmersiveBossAPI.setRotationImmediate(cnpc_immersiveboss$self(), rotation);
    }

    @Override
    public boolean startOrbit() {
        return ImmersiveBossAPI.startOrbit(cnpc_immersiveboss$self());
    }

    @Override
    public boolean startOrbit(Object durationSeconds) {
        return ImmersiveBossAPI.startOrbit(cnpc_immersiveboss$self(), durationSeconds);
    }

    @Override
    public boolean startOrbit(Object durationSeconds, Object speedMultiplier) {
        return ImmersiveBossAPI.startOrbit(cnpc_immersiveboss$self(), durationSeconds,
            speedMultiplier);
    }

    @Override
    public boolean startOrbit(Object durationSeconds, Object speedMultiplier,
                              Object distance, Object target, Object animation) {
        return ImmersiveBossAPI.startOrbit(cnpc_immersiveboss$self(), durationSeconds,
            speedMultiplier, distance, target, animation);
    }

    @Override
    public boolean startOrbit(Object durationSeconds, Object speedMultiplier,
                              Object maxDistance, Object minDistance,
                              Object target, Object animation) {
        return ImmersiveBossAPI.startOrbit(cnpc_immersiveboss$self(), durationSeconds,
            speedMultiplier, maxDistance, minDistance, target, animation);
    }

    @Override
    public boolean stopOrbit() {
        return ImmersiveBossAPI.stopOrbit(cnpc_immersiveboss$self());
    }

    @Override
    public boolean isOrbiting() {
        return ImmersiveBossAPI.isOrbiting(cnpc_immersiveboss$self());
    }

    @Override
    public boolean startDash(Object target, Object duration, Object speed) {
        return ImmersiveBossAPI.startDash(cnpc_immersiveboss$self(), target, duration, speed);
    }

    @Override
    public boolean startDash(Object target, Object duration, Object speed, Object option) {
        return ImmersiveBossAPI.startDash(cnpc_immersiveboss$self(), target, duration, speed, option);
    }

    @Override
    public boolean startDash(Object target, Object duration, Object speed,
                             Object first, Object second) {
        return ImmersiveBossAPI.startDash(cnpc_immersiveboss$self(), target, duration,
            speed, first, second);
    }

    @Override
    public boolean startDash(Object target, Object duration, Object speed,
                             Object threeDimensional, Object curve, Object animation) {
        return ImmersiveBossAPI.startDash(cnpc_immersiveboss$self(), target, duration,
            speed, threeDimensional, curve, animation);
    }

    @Override
    public boolean startDashTo(Object target, Object duration) {
        return ImmersiveBossAPI.startDashTo(cnpc_immersiveboss$self(), target, duration);
    }

    @Override
    public boolean startDashTo(Object target, Object duration, Object option) {
        return ImmersiveBossAPI.startDashTo(cnpc_immersiveboss$self(), target, duration, option);
    }

    @Override
    public boolean startDashTo(Object target, Object duration, Object first, Object second) {
        return ImmersiveBossAPI.startDashTo(cnpc_immersiveboss$self(), target, duration,
            first, second);
    }

    @Override
    public boolean startDashTo(Object target, Object duration,
                               Object threeDimensional, Object curve, Object animation) {
        return ImmersiveBossAPI.startDashTo(cnpc_immersiveboss$self(), target, duration,
            threeDimensional, curve, animation);
    }

    @Override
    public boolean stopDash() {
        return ImmersiveBossAPI.stopDash(cnpc_immersiveboss$self());
    }

    @Override
    public boolean isDashing() {
        return ImmersiveBossAPI.isDashing(cnpc_immersiveboss$self());
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target,
            animation, durationTicks);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, int struggleMode) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, int struggleMode, int difficulty) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode, difficulty);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, int struggleMode, int difficulty,
                              boolean returnToStart) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode, difficulty, returnToStart);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, boolean returnToStart, int struggleMode,
                              int difficulty) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode, difficulty, returnToStart);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, boolean returnToStart) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, boolean returnToStart,
                              String struggleMode) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart, struggleMode);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, boolean returnToStart,
                              String struggleMode, Integer difficulty) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart, struggleMode, difficulty);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, boolean returnToStart,
                              String struggleMode, int difficulty) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart, struggleMode, difficulty);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, boolean returnToStart, int struggleMode) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart, struggleMode);
    }

    /** Nashorn passes arithmetic expressions such as {@code 4.5 * 20} as doubles. */
    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              double durationTicks, boolean returnToStart, int struggleMode,
                              int difficulty) {
        if (!Double.isFinite(durationTicks) || durationTicks <= 0.0
            || durationTicks > Integer.MAX_VALUE) return false;
        return startThrow(target, animation, (int) Math.round(durationTicks),
            returnToStart, struggleMode, difficulty);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              Double durationTicks, Boolean returnToStart, Integer struggleMode,
                              Integer difficulty,
                              Object onEscape,
                              Object onFinish) {
        if (durationTicks == null || returnToStart == null || struggleMode == null
            || !Double.isFinite(durationTicks) || durationTicks <= 0.0
            || durationTicks > Integer.MAX_VALUE) return false;
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            (int) Math.round(durationTicks), struggleMode, difficulty, returnToStart,
            onEscape, onFinish);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, Integer struggleMode, Integer difficulty,
                              Object onEscape) {
        return startThrow(target, animation, durationTicks, struggleMode, difficulty,
            onEscape, null);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, Integer struggleMode, Integer difficulty,
                              Object onEscape,
                              Object onFinish) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode, difficulty, onEscape, onFinish);
    }

    @Override
    public boolean stopThrow(noppes.npcs.api.entity.IEntity target) {
        return ImmersiveBossAPI.stopThrow(target);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, String struggleMode) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target,
            animation, durationTicks, struggleMode);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, String struggleMode, Integer difficulty) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target,
            animation, durationTicks, struggleMode, difficulty);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, String struggleMode, int difficulty) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target,
            animation, durationTicks, struggleMode, difficulty);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, String struggleMode, Integer difficulty,
                              Object onEscape) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target,
            animation, durationTicks, struggleMode, difficulty, onEscape);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, String struggleMode, Integer difficulty,
                              Object onEscape,
                              Object onFinish) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target,
            animation, durationTicks, struggleMode, difficulty, onEscape, onFinish);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, String struggleMode, Integer difficulty,
                              Boolean returnToStart,
                              Object onEscape,
                              Object onFinish) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target,
            animation, durationTicks, struggleMode, difficulty, returnToStart,
            onEscape, onFinish);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, String struggleMode, Integer difficulty,
                              boolean returnToStart) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode, difficulty, returnToStart);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, String struggleMode,
                              boolean returnToStart) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode, returnToStart);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, int struggleMode,
                              boolean returnToStart) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode, returnToStart);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, Boolean returnToStart,
                              String struggleMode, Integer difficulty,
                              Object onEscape,
                              Object onFinish) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart, struggleMode, difficulty, onEscape, onFinish);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, Boolean returnToStart,
                              String struggleMode, Integer difficulty,
                              Object onEscape) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart, struggleMode, difficulty, onEscape);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, Boolean returnToStart, Integer struggleMode,
                              Integer difficulty,
                              Object onEscape,
                              Object onFinish) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart, struggleMode, difficulty, onEscape, onFinish);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, Boolean returnToStart, Integer struggleMode,
                              Integer difficulty,
                              Object onEscape) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, returnToStart, struggleMode, difficulty, onEscape);
    }

    @Override
    public boolean startThrow(noppes.npcs.api.entity.IEntity target, String animation,
                              int durationTicks, Integer struggleMode, Integer difficulty,
                              Boolean returnToStart, Object onEscape, Object onFinish) {
        return ImmersiveBossAPI.startThrow(cnpc_immersiveboss$self(), target, animation,
            durationTicks, struggleMode, difficulty, returnToStart, onEscape, onFinish);
    }

    @Override
    public boolean isThrowActive(noppes.npcs.api.entity.IEntity target) {
        return ImmersiveBossAPI.isThrowActive(target);
    }
}
