package sweda.cnpc_immersiveboss.api;

/** Script-facing circular movement shortcuts mixed into CNPC's NPC wrapper. */
public interface IOrbitNpc {
    boolean startOrbit();
    boolean startOrbit(Object durationSeconds);
    boolean startOrbit(Object durationSeconds, Object speedMultiplier);
    boolean startOrbit(Object durationSeconds, Object speedMultiplier,
                       Object distance, Object target, Object animation);
    boolean startOrbit(Object durationSeconds, Object speedMultiplier,
                       Object maxDistance, Object minDistance,
                       Object target, Object animation);
    boolean stopOrbit();
    boolean isOrbiting();
}
