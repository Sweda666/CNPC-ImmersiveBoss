package sweda.cnpc_immersiveboss.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.entity.IEntity;
import noppes.npcs.entity.EntityNPCInterface;
import sweda.cnpc_immersiveboss.api.EffectCollisionCallback;

import java.lang.reflect.Method;
import java.util.concurrent.ThreadLocalRandom;

public final class ImmersiveEffectAPI {

    private ImmersiveEffectAPI() {}

    public static long spawnFromNpc(EntityNPCInterface anchor, Entity owner, String model,
                                    String animation, double x, double y, double z,
                                    float rotation, float pitch, int duration,
                                    int repeatDelay, Object callback) {
        if (anchor == null) return -1L;
        return spawn(anchor.level(), owner, model, animation,
            anchor.getX() + x, anchor.getY() + anchor.getBbHeight() * 0.5D + y,
            anchor.getZ() + z, rotation, pitch, duration, repeatDelay, callback);
    }

    public static long spawnFromWorld(ServerLevel level, Entity owner, String model,
                                      String animation, double x, double y, double z,
                                      float rotation, float pitch, int duration,
                                      int repeatDelay, Object callback) {
        return spawn(level, owner, model, animation, x, y, z,
            rotation, pitch, duration, repeatDelay, callback);
    }

    public static long spawnFromNpc(EntityNPCInterface anchor, Entity owner, String model,
                                    String animation, double x, double y, double z,
                                    int duration, int repeatDelay, Object callback) {
        return spawnFromNpc(anchor, owner, model, animation, x, y, z,
            owner == null ? 0.0F : owner.getYRot(), 0.0F, duration, repeatDelay, callback);
    }

    public static long spawnFromWorld(ServerLevel level, Entity owner, String model,
                                      String animation, double x, double y, double z,
                                      int duration, int repeatDelay, Object callback) {
        return spawn(level, owner, model, animation, x, y, z,
            owner == null ? 0.0F : owner.getYRot(), 0.0F, duration, repeatDelay, callback);
    }

    private static long spawn(Level world, Entity owner, String modelPath,
                              String animation, double x, double y, double z,
                              float rotation, float pitch, int duration,
                              int repeatDelay, Object callbackValue) {
        if (!(world instanceof ServerLevel level) || duration <= 0) return -1L;
        if (!Float.isFinite(rotation) || !Float.isFinite(pitch)) {
            throw new IllegalArgumentException("rotation and pitch must be finite degrees");
        }
        ResourceLocation model = ResourceLocation.tryParse(modelPath);
        if (model == null || model.getPath().isBlank()) return -1L;
        EffectCollisionCallback callback = callback(callbackValue);
        ImmersiveEffectEntity effect = ImmersiveEffectEntities.EFFECT.get().create(level);
        if (effect == null) return -1L;
        long id = ThreadLocalRandom.current().nextLong(1L, Long.MAX_VALUE);
        effect.moveTo(x, y, z, rotation, pitch);
        effect.initialize(model, animation, duration, repeatDelay, owner, id, callback);
        return level.addFreshEntity(effect) ? id : -1L;
    }

    private static EffectCollisionCallback callback(Object value) {
        if (value == null) return null;
        if (value instanceof EffectCollisionCallback callback) return callback;
        Class<?> type = value.getClass();
        if (!(type.getName().equals("org.openjdk.nashorn.api.scripting.ScriptObjectMirror")
            || type.getName().equals("jdk.nashorn.api.scripting.ScriptObjectMirror"))) {
            throw new IllegalArgumentException("onCollision must be a script function or null");
        }
        Method method;
        try {
            if (!(Boolean) type.getMethod("isFunction").invoke(value)) {
                throw new IllegalArgumentException("onCollision must be a script function or null");
            }
            method = type.getMethod("to", Class.class);
            return (EffectCollisionCallback) method.invoke(value, EffectCollisionCallback.class);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalArgumentException("Unable to adapt onCollision callback", exception);
        }
    }

    public static IEntity wrap(Entity entity) {
        return entity == null ? null : NpcAPI.Instance().getIEntity(entity);
    }
}
