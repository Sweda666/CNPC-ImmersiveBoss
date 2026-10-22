package sweda.cnpc_immersiveboss.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import noppes.npcs.client.renderer.RenderNPCInterface;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sweda.cnpc_immersiveboss.entity.NpcTurnSpeedManager;

/** Prevents CNPC's idle render path from replacing a limited body yaw. */
@Mixin(value = RenderNPCInterface.class, remap = false)
public abstract class MixinRenderNPCInterface {
    private static final String RENDER_METHOD =
        "render(Lnoppes/npcs/entity/EntityNPCInterface;FF"
        + "Lcom/mojang/blaze3d/vertex/PoseStack;"
        + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Redirect(method = RENDER_METHOD,
        at = @At(value = "FIELD",
            target = "Lnoppes/npcs/entity/EntityNPCInterface;yBodyRot:F",
            opcode = 181),
        remap = false, require = 0)
    private void cnpc_immersiveboss$keepLimitedBodyYaw(
            EntityNPCInterface npc, float orientation) {
        if (!NpcTurnSpeedManager.isRotationLimitEnabledForRender(npc)) {
            npc.yBodyRot = orientation;
        }
    }

    @Redirect(method = RENDER_METHOD,
        at = @At(value = "FIELD",
            target = "Lnoppes/npcs/entity/EntityNPCInterface;yBodyRotO:F",
            opcode = 181),
        remap = false, require = 0)
    private void cnpc_immersiveboss$keepLimitedPreviousBodyYaw(
            EntityNPCInterface npc, float orientation) {
        if (!NpcTurnSpeedManager.isRotationLimitEnabledForRender(npc)) {
            npc.yBodyRotO = orientation;
        }
    }
}
