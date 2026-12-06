package sweda.cnpc_immersiveboss.client.renderer;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import sweda.cnpc_immersiveboss.entity.ImmersiveEffectEntity;

public final class ImmersiveEffectGeoModel extends GeoModel<ImmersiveEffectEntity> {
    @Override
    public ResourceLocation getModelResource(ImmersiveEffectEntity entity) {
        return entity.getModelResource();
    }

    @Override
    public ResourceLocation getTextureResource(ImmersiveEffectEntity entity) {
        ResourceLocation model = entity.getModelResource();
        if (model == null) return ResourceLocation.withDefaultNamespace("textures/misc/white.png");
        String path = model.getPath();
        if (path.startsWith("geo/")) path = path.substring(4);
        path = path.replaceFirst("\\.geo\\.json$", ".png");
        return ResourceLocation.fromNamespaceAndPath(model.getNamespace(), "textures/entity/" + path);
    }

    @Override
    public ResourceLocation getAnimationResource(ImmersiveEffectEntity entity) {
        ResourceLocation model = entity.getModelResource();
        if (model == null) return ResourceLocation.withDefaultNamespace("animations/missing.animation.json");
        String path = model.getPath();
        if (path.startsWith("geo/")) path = path.substring(4);
        path = path.replaceFirst("\\.geo\\.json$", ".animation.json");
        return ResourceLocation.fromNamespaceAndPath(model.getNamespace(), "animations/" + path);
    }
}
