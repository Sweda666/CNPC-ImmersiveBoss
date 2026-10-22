package sweda.cnpc_immersiveboss.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sweda.cnpc_immersiveboss.api.IPushResistance;
import sweda.cnpc_immersiveboss.entity.NpcTurnSpeedManager;

/**
 * Entity-level mixin — NO AABB manipulation.
 * Only exists as a placeholder for future OBB-based entity picking (raycasting).
 * DO NOT call setBoundingBox() here — the AABB is managed by vanilla/CustomNPCs.
 */
@Mixin(Entity.class)
public abstract class MixinEntity {

    @Unique
    private boolean cnpc_immersiveboss$restoreLimitedYaw;

    @Unique
    private float cnpc_immersiveboss$yawBeforeLimitedSet;

    /** Captures direct entity yaw writes, including idle/non-combat NPC logic. */
    @Inject(method = "setYRot", at = @At("HEAD"))
    private void cnpc_immersiveboss$deferNpcYaw(float yaw, CallbackInfo ci) {
        if (!((Object) this instanceof EntityNPCInterface npc)
            || NpcTurnSpeedManager.isInternalRotation()
            || !NpcTurnSpeedManager.shouldDeferRotation(npc, yaw)) {
            cnpc_immersiveboss$restoreLimitedYaw = false;
            return;
        }

        cnpc_immersiveboss$yawBeforeLimitedSet = npc.getYRot();
        cnpc_immersiveboss$restoreLimitedYaw = true;
    }

    @Inject(method = "setYRot", at = @At("RETURN"))
    private void cnpc_immersiveboss$restoreNpcYaw(float yaw, CallbackInfo ci) {
        if (!cnpc_immersiveboss$restoreLimitedYaw) return;
        cnpc_immersiveboss$restoreLimitedYaw = false;

        EntityNPCInterface npc = (EntityNPCInterface) (Object) this;
        float previousYaw = cnpc_immersiveboss$yawBeforeLimitedSet;
        NpcTurnSpeedManager.runInternalRotation(() -> npc.setYRot(previousYaw));
    }

    @Inject(method = "refreshDimensions", at = @At("TAIL"))
    private void cnpc_multihitbox$onRefreshDimensions(CallbackInfo ci) {
        // Intentionally empty — AABB must stay at vanilla default.
        // OBB data is accessed per-entity via IOBBHolder.
    }
    @Redirect(method = "push(Lnet/minecraft/world/entity/Entity;)V",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;push(DDD)V"))
    private void cnpc_immersiveboss$applyPushResistance(Entity pushed,
                                                         double x, double y, double z) {
        float resistance = 0.0F;
        if (pushed instanceof EntityNPCInterface npc
            && npc.stats != null
            && npc.stats.resistances instanceof IPushResistance pushResistance) {
            resistance = Mth.clamp(
                pushResistance.cnpc_immersiveboss$getPushResistance(), 0.0F, 1.0F);
        }
        double scale = 1.0 - resistance;
        pushed.push(x * scale, y * scale, z * scale);
    }
}
