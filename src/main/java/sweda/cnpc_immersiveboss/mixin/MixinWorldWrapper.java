package sweda.cnpc_immersiveboss.mixin;

import net.minecraft.server.level.ServerLevel;
import noppes.npcs.api.entity.IEntity;
import noppes.npcs.api.wrapper.WorldWrapper;
import org.spongepowered.asm.mixin.Mixin;
import sweda.cnpc_immersiveboss.api.IEffectWorld;
import sweda.cnpc_immersiveboss.entity.ImmersiveEffectAPI;

@Mixin(value = WorldWrapper.class, remap = false)
public abstract class MixinWorldWrapper implements IEffectWorld {
    @Override
    public long spawnEffect(IEntity owner, String model, String animation,
                            double x, double y, double z, float rotation, float pitch,
                            int duration, int repeatDelay, Object onCollision) {
        WorldWrapper world = (WorldWrapper) (Object) this;
        return ImmersiveEffectAPI.spawnFromWorld(world.getMCLevel(),
            owner == null ? null : owner.getMCEntity(), model, animation,
            x, y, z, rotation, pitch, duration, repeatDelay, onCollision);
    }

    @Override
    public long spawnEffect(String model, String animation, double x, double y, double z,
                            float rotation, float pitch, int duration,
                            int repeatDelay, Object onCollision) {
        return spawnEffect(null, model, animation, x, y, z, rotation, pitch,
            duration, repeatDelay, onCollision);
    }

    @Override
    public long spawnEffect(IEntity owner, String model, String animation,
                            double x, double y, double z, int duration,
                            int repeatDelay, Object onCollision) {
        WorldWrapper world = (WorldWrapper) (Object) this;
        if (world.getMCLevel() == null) return -1L;
        return ImmersiveEffectAPI.spawnFromWorld(world.getMCLevel(),
            owner == null ? null : owner.getMCEntity(), model, animation,
            x, y, z, duration, repeatDelay, onCollision);
    }

    @Override
    public long spawnEffect(String model, String animation, double x, double y, double z,
                            int duration, int repeatDelay, Object onCollision) {
        return spawnEffect(null, model, animation, x, y, z, duration, repeatDelay, onCollision);
    }
}
