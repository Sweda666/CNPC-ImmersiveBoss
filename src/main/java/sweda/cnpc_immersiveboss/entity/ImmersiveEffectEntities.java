package sweda.cnpc_immersiveboss.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import sweda.cnpc_immersiveboss.Cnpc_immersiveboss;

public final class ImmersiveEffectEntities {
    public static final DeferredRegister<EntityType<?>> REGISTER =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Cnpc_immersiveboss.MODID);

    public static final RegistryObject<EntityType<ImmersiveEffectEntity>> EFFECT = REGISTER.register(
        "scripted_effect", () -> EntityType.Builder.<ImmersiveEffectEntity>of(
                ImmersiveEffectEntity::new, MobCategory.MISC)
            .sized(0.01F, 0.01F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .noSave()
            .build("scripted_effect"));

    private ImmersiveEffectEntities() {}
}
