package sweda.cnpc_immersiveboss.client;

import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

/** Owns the off-screen target used by the cinematic compositor. */
public final class CinematicBarsFramebuffer {
    private static TextureTarget entityTarget;
    private static TextureTarget particleTarget;
    private static int width = -1, height = -1;
    private static boolean capturing;
    private static TextureTarget activeTarget;
    private static boolean capturedThisFrame;

    private CinematicBarsFramebuffer() {}

    public static boolean isSupported() {
        return sweda.cnpc_immersiveboss.config.ClientConfig.ENABLE_FRAMEBUFFER_FILTER.get()
            && !Minecraft.getInstance().getWindow().isFullscreen();
    }

    public static TextureTarget entityTarget() {
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
        if (entityTarget == null || width != w || height != h) {
            close();
            entityTarget = new TextureTarget(w, h, true, Minecraft.ON_OSX);
            width = w; height = h;
        }
        return entityTarget;
    }

    public static void close() {
        if (entityTarget != null) {
            entityTarget.destroyBuffers();
            entityTarget = null;
        }
        if (particleTarget != null) particleTarget.destroyBuffers();
        particleTarget = null;
        width = height = -1;
        capturing = capturedThisFrame = false;
        activeTarget = null;
    }

    public static boolean beginCapture() {
        if (!isSupported() || capturing || !CinematicBarsState.isActive() || !CinematicBarsState.keepEntities()) return false;
        TextureTarget target = entityTarget();
        target.setClearColor(0f, 0f, 0f, 0f);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        RenderSystem.viewport(0, 0, target.width, target.height);
        activeTarget = target; capturing = true; capturedThisFrame = true;
        return true;
    }

    public static boolean beginParticleCapture() {
        if (!isSupported() || capturing || !CinematicBarsState.isActive() || !CinematicBarsState.keepParticles()) return false;
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
        if (particleTarget == null || width != w || height != h) {
            if (particleTarget != null) particleTarget.destroyBuffers();
            particleTarget = new TextureTarget(w, h, true, Minecraft.ON_OSX);
        }
        particleTarget.setClearColor(0f, 0f, 0f, 0f);
        particleTarget.clear(Minecraft.ON_OSX);
        particleTarget.bindWrite(true);
        RenderSystem.viewport(0, 0, particleTarget.width, particleTarget.height);
        activeTarget = particleTarget; capturing = true; capturedThisFrame = true;
        return true;
    }

    public static void endCapture() {
        if (!capturing) return;
        if (activeTarget != null) activeTarget.unbindWrite();
        Minecraft mc = Minecraft.getInstance();
        mc.getMainRenderTarget().bindWrite(false);
        RenderSystem.viewport(0, 0, mc.getWindow().getWidth(), mc.getWindow().getHeight());
        capturing = false; activeTarget = null;
    }

    public static boolean hasCapture() { return capturedThisFrame && (entityTarget != null || particleTarget != null); }
    public static void resetFrame() { capturedThisFrame = false; }

    public static void compositeBars(int bar) {
        if (entityTarget != null) compositeTexture(entityTarget, true, bar);
    }

    /** Replays captured entities only inside the letterbox regions while a
     * screen is open, keeping widgets and the rest of the GUI untouched. */
    public static void compositeBarsClipped(int barGui, int guiWidth, int guiHeight,
                                            CinematicBarsState.FadeMode mode, float progress) {
        if (entityTarget == null) return;
        Minecraft mc = Minecraft.getInstance();
        int windowWidth = mc.getWindow().getWidth();
        int windowHeight = mc.getWindow().getHeight();
        float sx = windowWidth / (float) Math.max(1, guiWidth);
        float sy = windowHeight / (float) Math.max(1, guiHeight);
        int bar = Math.max(1, Math.round(barGui * sy));
        int left = 0, widthPx = windowWidth;
        if (mode == CinematicBarsState.FadeMode.HORIZONTAL_SLIDE) {
            widthPx = Math.round(windowWidth * progress);
            left = (windowWidth - widthPx) / 2;
        }
        RenderSystem.enableScissor(left, windowHeight - bar, widthPx, bar);
        compositeTexture(entityTarget, true, barGui);
        RenderSystem.enableScissor(left, 0, widthPx, bar);
        compositeTexture(entityTarget, true, barGui);
        RenderSystem.disableScissor();
    }

    public static void compositeParticles(int bar) {
        if (particleTarget != null) compositeTexture(particleTarget, false, bar);
    }

    private static void compositeTexture(TextureTarget target, boolean entities, int bar) {
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getWidth(), h = mc.getWindow().getHeight();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        // RenderTarget.blitToScreen installs its own physical-pixel
        // projection and leaves it bound.  Restore the caller's GUI
        // projection before returning; otherwise the next screen draw uses
        // window pixels as GUI units and appears shifted/scaled.
        RenderSystem.backupProjectionMatrix();
        try {
            // The target has transparent pixels everywhere except captured
            // objects, so replaying it preserves the world and reveals
            // filtered entities.
            target.blitToScreen(w, h, false);
        } finally {
            RenderSystem.restoreProjectionMatrix();
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    private static void drawFullscreenQuad(int w, int h) {
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        // The orthographic projection spans z=1000..3000; z=2000 keeps the
        // compositor quad inside the clip volume (z=0 was silently clipped,
        // making captured entities appear invisible).
        b.vertex(0, 0, 0).uv(0, 1).endVertex(); b.vertex(w, 0, 0).uv(1, 1).endVertex();
        b.vertex(w, h, 0).uv(1, 0).endVertex(); b.vertex(0, h, 0).uv(0, 0).endVertex();
        BufferUploader.drawWithShader(b.end());
    }
}
