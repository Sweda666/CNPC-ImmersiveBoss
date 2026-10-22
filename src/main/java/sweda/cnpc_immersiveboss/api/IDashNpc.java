package sweda.cnpc_immersiveboss.api;

/** Script-facing shortcuts for the server-authoritative dash movement API. */
public interface IDashNpc {
    boolean startDash(Object target, Object durationSeconds, Object speed);
    boolean startDash(Object target, Object durationSeconds, Object speed, Object curve);
    boolean startDash(Object target, Object durationSeconds, Object speed,
                      Object threeDimensional, Object curve);
    boolean startDash(Object target, Object durationSeconds, Object speed,
                      Object threeDimensional, Object curve, Object animation);

    boolean startDashTo(Object target, Object durationSeconds);
    boolean startDashTo(Object target, Object durationSeconds, Object curve);
    boolean startDashTo(Object target, Object durationSeconds,
                        Object threeDimensional, Object curve);
    boolean startDashTo(Object target, Object durationSeconds,
                        Object threeDimensional, Object curve, Object animation);

    boolean stopDash();
    boolean isDashing();
}
