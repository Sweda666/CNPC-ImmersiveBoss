package sweda.cnpc_immersiveboss.client.renderer;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import sweda.cnpc_immersiveboss.Cnpc_immersiveboss;
import sweda.cnpc_immersiveboss.entity.ImmersiveEffectEntities;

@Mod.EventBusSubscriber(modid = Cnpc_immersiveboss.MODID,
    bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ImmersiveEffectClientRegistration {
    private ImmersiveEffectClientRegistration() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ImmersiveEffectEntities.EFFECT.get(), ImmersiveEffectRenderer::new);
    }
}
