package sweda.cnpc_immersiveboss.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import org.slf4j.Logger;
import sweda.cnpc_immersiveboss.api.EffectCollisionCallback;
import sweda.cnpc_immersiveboss.config.GameplayConfig;
import sweda.cnpc_immersiveboss.hitbox.GeoHitboxDef;
import sweda.cnpc_immersiveboss.hitbox.GeoHitboxParser;
import sweda.cnpc_immersiveboss.hitbox.OBB;
import sweda.cnpc_immersiveboss.hitbox.OBBPhysics;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Short-lived, script-spawned GeckoLib visual entity with optional sensor OBBs. */
public class ImmersiveEffectEntity extends Entity implements GeoEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityDataAccessor<String> MODEL =
        SynchedEntityData.defineId(ImmersiveEffectEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> ANIMATION =
        SynchedEntityData.defineId(ImmersiveEffectEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DURATION =
        SynchedEntityData.defineId(ImmersiveEffectEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> YAW =
        SynchedEntityData.defineId(ImmersiveEffectEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PITCH =
        SynchedEntityData.defineId(ImmersiveEffectEntity.class, EntityDataSerializers.FLOAT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private final Map<UUID, Long> lastContacts = new HashMap<>();
    private final Set<UUID> contactsNow = new HashSet<>();
    private long spawnedAt;
    private long effectId;
    private int repeatDelay;
    private UUID ownerId;
    private transient EffectCollisionCallback collisionCallback;
    private transient List<GeoHitboxDef> collisionDefinitions;
    private transient ResourceLocation modelResource;
    private transient String cachedAnimationName;
    private transient RawAnimation cachedAnimation;

    public ImmersiveEffectEntity(EntityType<? extends ImmersiveEffectEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void initialize(ResourceLocation model, String animation, int durationTicks,
                           int repeatDelay, Entity owner, long effectId,
                           EffectCollisionCallback callback) {
        entityData.set(MODEL, model.toString());
        modelResource = model;
        entityData.set(ANIMATION, animation == null ? "" : animation);
        entityData.set(DURATION, Math.max(1, durationTicks));
        entityData.set(YAW, getYRot());
        entityData.set(PITCH, getXRot());
        this.spawnedAt = level().getGameTime();
        this.repeatDelay = Math.max(0, repeatDelay);
        this.ownerId = owner == null ? null : owner.getUUID();
        this.effectId = effectId;
        this.collisionCallback = callback;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(MODEL, "");
        entityData.define(ANIMATION, "");
        entityData.define(DURATION, 1);
        entityData.define(YAW, 0.0F);
        entityData.define(PITCH, 0.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (spawnedAt == 0L) spawnedAt = level().getGameTime();
        if (level().getGameTime() - spawnedAt >= entityData.get(DURATION)) {
            discard();
            return;
        }
        if (collisionCallback != null && GameplayConfig.ENABLE_EFFECT_COLLISION.get()) {
            tickSensorCollision();
        }
    }

    private void tickSensorCollision() {
        ResourceLocation model = getModelResource();
        if (model == null || level().getServer() == null) return;
        List<GeoHitboxDef> definitions = collisionDefinitions;
        if (definitions == null) {
            definitions = GeoHitboxParser.parse(model, level().getServer().getResourceManager());
            collisionDefinitions = definitions;
        }
        if (definitions.isEmpty()) return;

        Vec3 position = position();
        double yaw = Math.toRadians(180.0 - entityData.get(YAW));
        double cos = Math.cos(yaw), sin = Math.sin(yaw);
        double pitch = Math.toRadians(getEffectPitch());
        double pitchCos = Math.cos(pitch), pitchSin = Math.sin(pitch);
        OBB[] boxes = new OBB[definitions.size()];
        AABB broad = null;
        for (int i = 0; i < definitions.size(); i++) {
            GeoHitboxDef def = definitions.get(i);
            Vec3 modelCenter = def.center().scale(1.0 / 16.0);
            Vec3 rotatedCenter = toWorldAxis(modelCenter, cos, sin, pitchCos, pitchSin);
            Vec3 center = position.add(rotatedCenter);
            double rx = def.cubeRotation == null ? 0.0D : Math.toRadians(def.cubeRotation.x);
            double ry = def.cubeRotation == null ? 0.0D : Math.toRadians(def.cubeRotation.y);
            double rz = def.cubeRotation == null ? 0.0D : Math.toRadians(def.cubeRotation.z);
            Vec3 axisX = toWorldAxis(rotateCubeAxis(new Vec3(1, 0, 0), rx, ry, rz),
                cos, sin, pitchCos, pitchSin);
            Vec3 axisY = toWorldAxis(rotateCubeAxis(new Vec3(0, 1, 0), rx, ry, rz),
                cos, sin, pitchCos, pitchSin);
            Vec3 axisZ = toWorldAxis(rotateCubeAxis(new Vec3(0, 0, 1), rx, ry, rz),
                cos, sin, pitchCos, pitchSin);
            OBB box = new OBB(center, def.size.scale(1.0 / 32.0), axisX,
                axisY, axisZ);
            boxes[i] = box;
            AABB bounds = OBBPhysics.enclosingAABB(box);
            broad = broad == null ? bounds : broad.minmax(bounds);
        }
        if (broad == null) return;

        contactsNow.clear();
        Entity owner = ownerId == null ? null : ((ServerLevel) level()).getEntity(ownerId);
        for (Entity target : level().getEntities(this, broad,
                entity -> !(entity instanceof ImmersiveEffectEntity)
                    && (owner == null || entity != owner))) {
            boolean intersects = false;
            String hitboxName = null;
            for (int i = 0; i < boxes.length; i++) {
                if (OBBPhysics.intersects(boxes[i], target.getBoundingBox())) {
                    intersects = true;
                    hitboxName = definitions.get(i).boneName;
                    break;
                }
            }
            if (!intersects) continue;

            UUID targetId = target.getUUID();
            contactsNow.add(targetId);
            Long last = lastContacts.get(targetId);
            long now = level().getGameTime();
            if (last == null || (repeatDelay > 0 && now - last >= repeatDelay)) {
                lastContacts.put(targetId, now);
                try {
                    collisionCallback.onCollision(ImmersiveEffectAPI.wrap(owner),
                        ImmersiveEffectAPI.wrap(target), hitboxName, effectId);
                } catch (RuntimeException exception) {
                    LOGGER.error(
                        "Effect collision callback failed for effect {}", effectId, exception);
                }
            }
        }
        lastContacts.keySet().retainAll(contactsNow);
    }

    private static Vec3 rotateCubeAxis(Vec3 axis, double rx, double ry, double rz) {
        double cz = Math.cos(rz), sz = Math.sin(rz);
        Vec3 rotated = new Vec3(axis.x * cz - axis.y * sz,
            axis.x * sz + axis.y * cz, axis.z);
        double cy = Math.cos(ry), sy = Math.sin(ry);
        rotated = new Vec3(rotated.x * cy + rotated.z * sy,
            rotated.y, -rotated.x * sy + rotated.z * cy);
        double cx = Math.cos(rx), sx = Math.sin(rx);
        return new Vec3(rotated.x, rotated.y * cx - rotated.z * sx,
            rotated.y * sx + rotated.z * cx);
    }

    private static Vec3 toWorldAxis(Vec3 axis, double cos, double sin,
                                    double pitchCos, double pitchSin) {
        // GeckoLib bakes Bedrock X mirrored, then renders Y(180-yaw) * X(-pitch).
        double x = -axis.x;
        double y = axis.y * pitchCos + axis.z * pitchSin;
        double z = -axis.y * pitchSin + axis.z * pitchCos;
        return new Vec3(x * cos + z * sin, y, -x * sin + z * cos);
    }

    public ResourceLocation getModelResource() {
        if (modelResource == null) modelResource = ResourceLocation.tryParse(entityData.get(MODEL));
        return modelResource;
    }

    public String getAnimationName() {
        return entityData.get(ANIMATION);
    }

    public float getEffectYaw() {
        return entityData.get(YAW);
    }

    public float getEffectPitch() {
        return entityData.get(PITCH);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, state -> {
            String name = getAnimationName();
            if (name.isEmpty()) return PlayState.STOP;
            if (!name.equals(cachedAnimationName)) {
                cachedAnimationName = name;
                cachedAnimation = RawAnimation.begin().thenPlayAndHold(name);
            }
            return state.setAndContinue(cachedAnimation);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object entity) {
        return tickCount;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(MODEL, tag.getString("Model"));
        entityData.set(ANIMATION, tag.getString("Animation"));
        entityData.set(DURATION, Math.max(1, tag.getInt("Duration")));
        entityData.set(YAW, tag.contains("EffectRotation") ? tag.getFloat("EffectRotation") : getYRot());
        entityData.set(PITCH, tag.contains("EffectPitch") ? tag.getFloat("EffectPitch") : getXRot());
        spawnedAt = tag.getLong("SpawnedAt");
        repeatDelay = tag.getInt("RepeatDelay");
        effectId = tag.getLong("EffectId");
        if (tag.hasUUID("Owner")) ownerId = tag.getUUID("Owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Model", entityData.get(MODEL));
        tag.putString("Animation", entityData.get(ANIMATION));
        tag.putInt("Duration", entityData.get(DURATION));
        tag.putFloat("EffectRotation", getEffectYaw());
        tag.putFloat("EffectPitch", getEffectPitch());
        tag.putLong("SpawnedAt", spawnedAt);
        tag.putInt("RepeatDelay", repeatDelay);
        tag.putLong("EffectId", effectId);
        if (ownerId != null) tag.putUUID("Owner", ownerId);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean shouldRender(double cameraX, double cameraY, double cameraZ) {
        // Effects are visual geometry whose scale is independent of their tiny
        // non-interactive gameplay AABB and the client's entity-distance slider.
        double dx = getX() - cameraX;
        double dy = getY() - cameraY;
        double dz = getZ() - cameraZ;
        return dx * dx + dy * dy + dz * dz < 128.0D * 128.0D;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(8.0D);
    }
}
