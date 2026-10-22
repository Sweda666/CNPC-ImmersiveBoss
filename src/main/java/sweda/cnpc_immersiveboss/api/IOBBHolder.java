package sweda.cnpc_immersiveboss.api;

import sweda.cnpc_immersiveboss.hitbox.OBB;
import java.util.Map;

/** Per-entity OBB access and hitbox damage tracking. */
public interface IOBBHolder {
    Map<String, OBB> cnpc_immersiveboss$getBoneOBBs();
    void cnpc_immersiveboss$setBoneOBBs(Map<String, OBB> obbs);

    /** Records a new hit for damage attribution; null explicitly clears the record. */
    void cnpc_immersiveboss$setLastHitboxName(String name);
    /** Returns the last hitbox struck, retained until replaced or explicitly cleared. */
    String cnpc_immersiveboss$getLastHitboxName();

    /** Whether an external collision path has prepared a name for the next hurt call. */
    default boolean cnpc_immersiveboss$hasPendingHitboxName() {
        return false;
    }

    /** Finishes the pending attribution without clearing the retained hitbox name. */
    default void cnpc_immersiveboss$clearPendingHitboxName() {
    }
}
