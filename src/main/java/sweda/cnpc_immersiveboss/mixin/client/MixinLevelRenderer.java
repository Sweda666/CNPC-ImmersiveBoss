package sweda.cnpc_immersiveboss.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sweda.cnpc_immersiveboss.client.CinematicBarsClientEvents;
import sweda.cnpc_immersiveboss.client.CinematicBarsState;
import sweda.cnpc_immersiveboss.client.CinematicBarsFramebuffer;

/**
 * Places the letterbox in the native level render pipeline, immediately before
 * LevelRenderer starts its entity pass. Native entities and particles therefore
 * render over the black bars without a second, misaligned render pass.
 */
@Mixin(value = LevelRenderer.class, priority = 900)
public abstract class MixinLevelRenderer {
    @Inject(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            ordinal = 0,
            shift = At.Shift.BEFORE
        ),
        require = 0
    )
    private void cnpc_immersiveboss$drawBarsBeforeEntities(PoseStack poseStack, float partialTick,
                                                            long gameTime, boolean renderBlockOutline,
                                                            Camera camera, net.minecraft.client.renderer.GameRenderer gameRenderer,
                                                            net.minecraft.client.renderer.LightTexture lightTexture,
                                                            org.joml.Matrix4f projectionMatrix, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!CinematicBarsState.isActive()
            || (!CinematicBarsState.keepEntities() && !CinematicBarsState.keepParticles())) return;
        if (mc.level == null) return;
        int width = mc.getWindow().getWidth();
        int height = mc.getWindow().getHeight();
        int bar = Math.min(height / 2,
            Math.round(CinematicBarsState.width() * CinematicBarsState.progress()));
        if (bar <= 0) return;
        CinematicBarsFramebuffer.beginCapture();
    }
}
