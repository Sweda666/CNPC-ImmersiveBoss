package sweda.cnpc_immersiveboss.event;

import net.minecraft.util.Mth;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import noppes.npcs.api.wrapper.WrapperNpcAPI;
import noppes.npcs.constants.EnumScriptType;
import noppes.npcs.entity.EntityNPCInterface;
import sweda.cnpc_immersiveboss.api.HitboxCollideEvent;
import sweda.cnpc_immersiveboss.api.IOBBHolder;
import sweda.cnpc_immersiveboss.api.IPushResistance;
import sweda.cnpc_immersiveboss.entity.NpcTurnSpeedManager;
import sweda.cnpc_immersiveboss.hitbox.GeoHitboxDef;
import sweda.cnpc_immersiveboss.hitbox.HitboxDamageManager;
import sweda.cnpc_immersiveboss.hitbox.HitboxPerformanceStats;
import sweda.cnpc_immersiveboss.hitbox.OBB;
import sweda.cnpc_immersiveboss.hitbox.OBBPhysics;
import sweda.cnpc_immersiveboss.throwing.ThrowManager;

import java.util.*;

/**
 * Tick-level OBB entity collision detection following HitboxAPI's pattern.
 * Runs on ServerTickEvent.END — detects OBB overlaps between NPCs and other entities,
 * applies mutual push forces, and fires CNPC script hook (HitboxCollideEvent).
 */
public class EntityCollisionListener {

    /** Track collide events per tick to avoid duplicate firings per entity pair.
     *  Uses two longs packed as a key instead of String concatenation. */
    private static final Set<Long> firedPairs = new HashSet<>();
    private static final Map<Integer, CollisionBoxMeta[]> COLLISION_METADATA = new HashMap<>();

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            for (net.minecraft.server.level.ServerLevel level :
                    event.getServer().getAllLevels()) {
                for (Entity entity : level.getAllEntities()) {
                    if (entity instanceof EntityNPCInterface npc) {
                        NpcTurnSpeedManager.prepare(npc);
                    }
                }
            }
            return;
        }
        if (event.phase != TickEvent.Phase.END) return;

        firedPairs.clear();

        for (net.minecraft.server.level.ServerLevel level :
                event.getServer().getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof EntityNPCInterface npc)) continue;
                NpcTurnSpeedManager.apply(npc);
                // Per-tick hitbox maintenance — fallback for CustomNPCs builds
                // where EntityNPCInterface.tick()/remove() are not mixin-injectable
                // (idempotent alongside the mixin path).
                NpcHitboxTickHandler.onNpcTick(npc);
                HitboxDamageManager.tick(npc);
                if (!(entity instanceof IOBBHolder holderA)) continue;

                Map<String, OBB> obbsA = holderA.cnpc_immersiveboss$getBoneOBBs();
                if (obbsA.isEmpty()) continue;

                Vec3 posA = npc.position();
                // During a throw the victim is intentionally teleported onto the
                // NPC.  Letting the physical hitbox resolver push that pair apart
                // adds velocity to the NPC every tick and makes it drift.
                boolean throwActiveA = ThrowManager.isActive(entity);
                // Sensors participate in overlap events; only physical boxes apply push forces.
                CollisionBoxMeta[] metadataA = getCollisionMetadata(entity.getId(), obbsA);
                OBB[] worldObbsA = new OBB[metadataA.length];
                AABB broad = null;
                for (int i = 0; i < metadataA.length; i++) {
                    OBB rel = obbsA.get(metadataA[i].name);
                    OBB worldObb = new OBB(rel.center.add(posA), rel.halfExtents,
                        rel.axisX, rel.axisY, rel.axisZ);
                    worldObbsA[i] = worldObb;
                    AABB obbBounds = OBBPhysics.enclosingAABB(worldObb);
                    broad = broad == null ? obbBounds : broad.minmax(obbBounds);
                }

                if (broad == null) continue;
                broad = broad.inflate(0.5);

                List<Entity> nearby = level.getEntities(entity, broad,
                    e -> e != entity && !e.noPhysics && !e.isPassengerOfSameVehicle(entity));
                HitboxPerformanceStats.collisionCandidates(nearby.size());

                for (Entity other : nearby) {
                    if (other instanceof IOBBHolder holderB
                        && !holderB.cnpc_immersiveboss$getBoneOBBs().isEmpty()) {
                        Map<String, OBB> obbsB = holderB.cnpc_immersiveboss$getBoneOBBs();
                        Vec3 posB = other.position();
                        CollisionBoxMeta[] metadataB = getCollisionMetadata(other.getId(), obbsB);
                        OBB[] worldObbsB = new OBB[metadataB.length];
                        for (int i = 0; i < metadataB.length; i++) {
                            OBB rel = obbsB.get(metadataB[i].name);
                            worldObbsB[i] = new OBB(rel.center.add(posB), rel.halfExtents,
                                rel.axisX, rel.axisY, rel.axisZ);
                        }

                        boolean pushed = false;
                        for (int ia = 0; ia < worldObbsA.length; ia++) {
                            OBB obbA = worldObbsA[ia];
                            for (int ib = 0; ib < worldObbsB.length; ib++) {
                                HitboxPerformanceStats.satTest();
                                if (OBBPhysics.intersects(obbA, worldObbsB[ib])) {
                                    if (!pushed && metadataA[ia].physical && metadataB[ib].physical
                                        && !throwActiveA && !ThrowManager.isActive(other)) {
                                        pushMutual(entity, other, obbA);
                                        pushed = true;
                                    }
                                    HitboxDamageManager.onCollision(npc, metadataA[ia].name, other);
                                    fireCollideHook(npc, other, metadataA[ia].name, metadataB[ib].name);
                                }
                            }
                        }
                    } else {
                        AABB otherBB = other.getBoundingBox();
                        boolean pushed = false;
                        for (int ia = 0; ia < worldObbsA.length; ia++) {
                            HitboxPerformanceStats.satTest();
                            OBB obbA = worldObbsA[ia];
                            if (OBBPhysics.intersects(obbA, otherBB)) {
                                if (!pushed && metadataA[ia].physical
                                    && !throwActiveA && !ThrowManager.isActive(other)) {
                                    pushMutual(entity, other, obbA);
                                    pushed = true;
                                }
                                HitboxDamageManager.onCollision(npc, metadataA[ia].name, other);
                                fireCollideHook(npc, other, metadataA[ia].name, "AABB");
                            }
                        }
                    }
                }
            }
        }
        HitboxPerformanceStats.report(event.getServer().overworld().getGameTime());
    }

    private static void fireCollideHook(EntityNPCInterface npc, Entity other,
                                         String hitboxAName, String hitboxBName) {
        // Packed key to avoid string concatenation in hot path
        long pairKey = ((long) npc.getId() << 32) | ((long) other.getId() & 0xFFFF_FFFFL);
        pairKey = pairKey * 31 + hitboxAName.hashCode();
        pairKey = pairKey * 31 + hitboxBName.hashCode();
        if (!firedPairs.add(pairKey)) return;

        if (!npc.script.isEnabled() || npc.script.getScripts().isEmpty()) return;

        HitboxCollideEvent collideEvent = new HitboxCollideEvent(
            npc.wrappedNPC, other, hitboxAName, hitboxBName);

        npc.script.runScript(EnumScriptType.COLLIDE, collideEvent);
        WrapperNpcAPI.EVENT_BUS.post(collideEvent);
    }

    /** Push both entities apart from OBB center, syncing velocity to clients for players. */
    private static void pushMutual(Entity self, Entity other, OBB obb) {
        double dx = other.getX() - obb.center.x;
        double dz = other.getZ() - obb.center.z;
        double maxDist = Math.max(Math.abs(dx), Math.abs(dz));
        if (maxDist < 0.01) {
            dx = self.level().getRandom().nextDouble() - 0.5;
            dz = self.level().getRandom().nextDouble() - 0.5;
            maxDist = Math.max(Math.abs(dx), Math.abs(dz));
        }
        if (maxDist < 0.01) return;

        maxDist = Math.sqrt(maxDist);
        dx /= maxDist;
        dz /= maxDist;
        double force = Math.min(1.0 / maxDist, 1.0) * 0.05;
        double selfForce = force * (1.0 - getPushResistance(self));
        double otherForce = force * (1.0 - getPushResistance(other));

        // Push other AWAY from OBB center
        other.setDeltaMovement(other.getDeltaMovement().add(dx * otherForce, 0,
            dz * otherForce));
        // Push self AWAY from other
        self.setDeltaMovement(self.getDeltaMovement().add(-dx * selfForce, 0,
            -dz * selfForce));

        // Sync velocity to client for players (required for setDeltaMovement to take effect)
        if (other instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
        if (self instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
    }

    private static float getPushResistance(Entity entity) {
        if (!(entity instanceof EntityNPCInterface npc)
            || npc.stats == null
            || !(npc.stats.resistances instanceof IPushResistance resistance)) {
            return 0.0F;
        }
        return Mth.clamp(resistance.cnpc_immersiveboss$getPushResistance(), 0.0F, 1.0F);
    }

    public static void clearCollisionMetadata(int entityId) {
        COLLISION_METADATA.remove(entityId);
    }

    private static CollisionBoxMeta[] getCollisionMetadata(int entityId, Map<String, OBB> obbs) {
        CollisionBoxMeta[] metadata = COLLISION_METADATA.get(entityId);
        if (metadata != null && metadata.length == obbs.size()) {
            int index = 0;
            boolean matches = true;
            for (String name : obbs.keySet()) {
                if (!metadata[index++].name.equals(name)) {
                    matches = false;
                    break;
                }
            }
            if (matches) return metadata;
        }

        metadata = new CollisionBoxMeta[obbs.size()];
        int index = 0;
        for (String name : obbs.keySet()) {
            metadata[index++] = new CollisionBoxMeta(name, GeoHitboxDef.isPhysicalBone(name));
        }
        COLLISION_METADATA.put(entityId, metadata);
        return metadata;
    }

    private record CollisionBoxMeta(String name, boolean physical) {}
}
