package sweda.cnpc_immersiveboss.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import sweda.cnpc_immersiveboss.entity.ImmersiveEffectEntity;

public final class ImmersiveEffectRenderer extends GeoEntityRenderer<ImmersiveEffectEntity> {
    public ImmersiveEffectRenderer(EntityRendererProvider.Context context) {
        super(context, new ImmersiveEffectGeoModel());
        shadowRadius = 0.0F;
    }

    @Override
    protected void applyRotations(ImmersiveEffectEntity entity, PoseStack poseStack,
                                  float ageInTicks, float rotationYaw, float partialTick) {
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getEffectYaw()));
        poseStack.mulPose(Axis.XP.rotationDegrees(-entity.getEffectPitch()));
    }
}
