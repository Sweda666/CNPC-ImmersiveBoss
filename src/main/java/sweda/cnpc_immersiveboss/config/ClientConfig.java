package sweda.cnpc_immersiveboss.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SHOW_OBB_NAMES;
    public static final ForgeConfigSpec.BooleanValue DAMAGE_PARTICLES_FOLLOW_HITBOX;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CINEMATIC_BARS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FRAMEBUFFER_FILTER;
    public static final ForgeConfigSpec.BooleanValue PRESERVE_CINEMATIC_PARTICLES;
    public static final ForgeConfigSpec.BooleanValue DISABLE_FILTER_WITH_SHADERS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("debug");
        SHOW_OBB_NAMES = builder
            .comment("Show each OBB name at its center while F3+B hitboxes are enabled.")
            .define("showObbNames", true);
        builder.pop();

        builder.push("effects");
        DAMAGE_PARTICLES_FOLLOW_HITBOX = builder
            .comment("Place damage, critical-hit, and damage-indicator particles at the hit OBB when available.")
            .define("damageParticlesFollowHitbox", true);
        builder.pop();

        builder.push("cinematicBars");
        ENABLE_CINEMATIC_BARS = builder
            .comment("Enable the cinematic letterbox bars by default.")
            .define("enable", false);
        ENABLE_FRAMEBUFFER_FILTER = builder
            .comment("Use framebuffer compositing for entity/particle filtering when supported.")
            .define("enableFramebufferFilter", false);
        PRESERVE_CINEMATIC_PARTICLES = builder
            .comment("Keep particles visible above cinematic bars when filtering is enabled.")
            .define("preserveParticles", true);
        DISABLE_FILTER_WITH_SHADERS = builder
            .comment("Disable filtered compositing when Fabulous or shader pipelines are active.")
            .define("disableFilterWithShaders", true);
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {}
}
