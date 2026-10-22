package sweda.cnpc_immersiveboss.client;

/** Client-side timeline for the temporary cinematic letterbox effect. */
public final class CinematicBarsState {
    public enum FadeMode { TRANSPARENT, VERTICAL_SLIDE, HORIZONTAL_SLIDE }

    private static boolean active;
    private static FadeMode mode = FadeMode.TRANSPARENT;
    private static int fadeInTicks, holdTicks, fadeOutTicks, width;
    private static boolean keepEntities, keepParticles;
    private static int age;

    private CinematicBarsState() {}

    public static void start(FadeMode newMode, int in, int hold, int out, int barWidth,
                             boolean entities, boolean particles) {
        if (!sweda.cnpc_immersiveboss.config.ClientConfig.ENABLE_CINEMATIC_BARS.get()) {
            active = false;
            return;
        }
        if (!sweda.cnpc_immersiveboss.config.ClientConfig.PRESERVE_CINEMATIC_PARTICLES.get()) {
            particles = false;
        }
        mode = newMode == null ? FadeMode.TRANSPARENT : newMode;
        fadeInTicks = Math.max(0, in);
        holdTicks = Math.max(0, hold);
        fadeOutTicks = Math.max(0, out);
        width = Math.max(0, barWidth);
        keepEntities = entities;
        keepParticles = particles;
        age = 0;
        active = width > 0;
    }

    public static void clear() {
        active = false; age = 0;
        CinematicBarsFramebuffer.close();
    }

    public static void tick() {
        if (!active) return;
        age++;
        if (age >= fadeInTicks + holdTicks + fadeOutTicks) {
            active = false;
            keepEntities = false;
            keepParticles = false;
            CinematicBarsFramebuffer.endCapture();
        }
    }

    public static boolean isActive() { return active; }
    public static FadeMode mode() { return mode; }
    public static boolean keepEntities() { return keepEntities; }
    public static boolean keepParticles() { return keepParticles; }

    /** 0..1 progress used by the renderer. */
    public static float progress() {
        if (!active) return 0f;
        if (fadeInTicks > 0 && age < fadeInTicks) return age / (float) fadeInTicks;
        int endHold = fadeInTicks + holdTicks;
        if (age < endHold || fadeOutTicks <= 0) return 1f;
        return Math.max(0f, 1f - (age - endHold) / (float) fadeOutTicks);
    }

    public static int width() { return width; }
}
