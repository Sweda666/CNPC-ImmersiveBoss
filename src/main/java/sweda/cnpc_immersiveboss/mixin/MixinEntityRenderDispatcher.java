package sweda.cnpc_immersiveboss.mixin;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sweda.cnpc_immersiveboss.client.ThrowClientState;
import sweda.cnpc_immersiveboss.client.CinematicBarsState;
import sweda.cnpc_immersiveboss.client.CinematicBarsClientEvents;
import sweda.cnpc_immersiveboss.client.CinematicBarsFramebuffer;

/** Prevents the real victim from being drawn alongside the Gecko puppet. */
@Mixin(EntityRenderDispatcher.class)
public abstract class MixinEntityRenderDispatcher {
    @Inject(
        method = "render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void cnpc_immersiveboss$hideThrowVictim(
            Entity entity, double x, double y, double z, float yRot, float partialTick,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            net.minecraft.client.renderer.MultiBufferSource bufferSource,
            int packedLight, CallbackInfo ci) {
        // Set up the stencil exactly when the native entity pass begins. This
        // avoids marking terrain pixels and is reliable across mapping changes.
        if (CinematicBarsState.isActive() && CinematicBarsState.keepEntities()) {
            CinematicBarsFramebuffer.beginCapture();
            CinematicBarsClientEvents.beginStencilMarking();
        }
        if (entity != null && ThrowClientState.isActiveForTarget(entity.getId())) {
            ci.cancel();
        }
    }
}
