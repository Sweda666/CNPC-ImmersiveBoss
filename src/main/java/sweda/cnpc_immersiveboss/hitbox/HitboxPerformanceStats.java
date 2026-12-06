package sweda.cnpc_immersiveboss.hitbox;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.concurrent.atomic.LongAdder;

/** Low-frequency diagnostics for hitbox hot paths; active only with debug logging. */
public final class HitboxPerformanceStats {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final LongAdder CAPTURED_OBBS = new LongAdder();
    private static final LongAdder SYNCED_OBB_SNAPSHOTS = new LongAdder();
    private static final LongAdder COLLISION_CANDIDATES = new LongAdder();
    private static final LongAdder SAT_TESTS = new LongAdder();

    private HitboxPerformanceStats() {}

    public static void capturedObb() {
        if (LOGGER.isDebugEnabled()) CAPTURED_OBBS.increment();
    }

    public static void syncedObbSnapshot() {
        if (LOGGER.isDebugEnabled()) SYNCED_OBB_SNAPSHOTS.increment();
    }

    public static void collisionCandidates(int count) {
        if (LOGGER.isDebugEnabled()) COLLISION_CANDIDATES.add(count);
    }

    public static void satTest() {
        if (LOGGER.isDebugEnabled()) SAT_TESTS.increment();
    }

    public static void report(long gameTime) {
        if (!LOGGER.isDebugEnabled() || gameTime % 100 != 0) return;
        LOGGER.debug("[HitboxPerf] last 100 ticks: capturedObbs={}, syncedSnapshots={}, candidates={}, satTests={}",
            CAPTURED_OBBS.sumThenReset(), SYNCED_OBB_SNAPSHOTS.sumThenReset(),
            COLLISION_CANDIDATES.sumThenReset(), SAT_TESTS.sumThenReset());
    }
}
