package sweda.cnpc_immersiveboss.hitbox;

import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Client-side storage for hitbox definitions.
 * Populated by the render mixin, read by the tick mixin.
 * Entries are tied to the model they were parsed from — a model change
 * invalidates the cached defs so they get re-parsed / re-synced.
 */
public final class ClientHitboxData {

    private static final Map<Integer, ResourceLocation> MODELS = new HashMap<>();
    private static final Map<Integer, List<GeoHitboxDef>> DATA = new HashMap<>();
    /** Models already synced to the server (client → server SyncHitboxPacket state). */
    private static final Map<Integer, ResourceLocation> SYNCED_MODELS = new HashMap<>();
    /** NPCs whose latest render produced non-empty OBBs. */
    private static final Set<Integer> ACTIVE_OBBS = new HashSet<>();
    /** Last client game tick for which animated OBBs were sent to the server. */
    private static final Map<Integer, Long> LAST_OBB_SYNC_TICKS = new HashMap<>();
    /** Last client game tick for which animated OBBs were captured from GeckoLib. */
    private static final Map<Integer, Long> LAST_OBB_CAPTURE_TICKS = new HashMap<>();

    private ClientHitboxData() {}

    /**
     * Model-change-aware sync gate: returns true (and records the model) when the
     * given entity's model has not been synced to the server yet — callers should
     * then send a fresh SyncHitboxPacket.
     */
    public static boolean shouldSyncModel(int entityId, ResourceLocation model) {
        if (model == null) return false;
        ResourceLocation prev = SYNCED_MODELS.get(entityId);
        if (prev != null && prev.equals(model)) return false;
        SYNCED_MODELS.put(entityId, model);
        return true;
    }

    public static void put(int entityId, ResourceLocation model, List<GeoHitboxDef> defs) {
        if (!Objects.equals(MODELS.get(entityId), model)) {
            LAST_OBB_CAPTURE_TICKS.remove(entityId);
            LAST_OBB_SYNC_TICKS.remove(entityId);
        }
        DATA.put(entityId, defs);
        MODELS.put(entityId, model);
    }

    /** Unchecked lookup (render path — data was just put for the current model). */
    public static List<GeoHitboxDef> get(int entityId) {
        return DATA.get(entityId);
    }

    /** Returns cached defs only if they belong to the given model; null otherwise. */
    public static List<GeoHitboxDef> getForModel(int entityId, ResourceLocation model) {
        if (!DATA.containsKey(entityId)) return null;
        ResourceLocation stored = MODELS.get(entityId);
        if (Objects.equals(stored, model)) {
            return DATA.get(entityId);
        }
        return null;
    }

    public static void markObbsActive(int entityId) {
        ACTIVE_OBBS.add(entityId);
    }

    /**
     * Render hooks can run many times per game tick.  Server collision state
     * only advances once per tick, so sending every render frame needlessly
     * queues and copies the complete OBB map on the server.
     */
    public static boolean shouldSyncObbs(int entityId, long gameTime) {
        Long previous = LAST_OBB_SYNC_TICKS.put(entityId, gameTime);
        return previous == null || previous.longValue() != gameTime;
    }

    /**
     * Animated OBBs only need one render sample per client game tick.  The
     * server and collision systems also advance at tick rate; recapturing the
     * complete GeckoLib bone tree for every render frame wastes most of the
     * render thread while leaving collision data unchanged.
     */
    public static boolean shouldCaptureObbs(int entityId, long gameTime) {
        Long previous = LAST_OBB_CAPTURE_TICKS.put(entityId, gameTime);
        return previous == null || previous.longValue() != gameTime;
    }

    /** Returns true only for the transition from non-empty OBBs to empty. */
    public static boolean shouldSyncEmptyObbs(int entityId) {
        return ACTIVE_OBBS.remove(entityId);
    }

    public static Map<Integer, ResourceLocation> snapshotModels() {
        return new HashMap<>(MODELS);
    }

    /** Clears all client hitbox state after a resource-manager reload. */
    public static void clearAll() {
        DATA.clear();
        MODELS.clear();
        SYNCED_MODELS.clear();
        ACTIVE_OBBS.clear();
        LAST_OBB_SYNC_TICKS.clear();
        LAST_OBB_CAPTURE_TICKS.clear();
    }

    public static void remove(int entityId) {
        DATA.remove(entityId);
        MODELS.remove(entityId);
        SYNCED_MODELS.remove(entityId);
        ACTIVE_OBBS.remove(entityId);
        LAST_OBB_SYNC_TICKS.remove(entityId);
        LAST_OBB_CAPTURE_TICKS.remove(entityId);
    }
}
