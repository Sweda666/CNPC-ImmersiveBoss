package sweda.cnpc_immersiveboss.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import org.lwjgl.opengl.GL11;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import sweda.cnpc_immersiveboss.config.ClientConfig;

/** Renders the letterbox bars in screen space and advances their timeline. */
public final class CinematicBarsClientEvents {
    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();
    private static boolean stencilActive;
    private static boolean stencilUsable;
    private static boolean stencilCompositePending;
    private static boolean worldBarsDrawn;
    private CinematicBarsClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            worldBarsDrawn = false;
            CinematicBarsFramebuffer.resetFrame();
        }
        if (event.phase == TickEvent.Phase.END) CinematicBarsState.tick();
    }

    public static void drawWorldBarsOnce() {
        // The framebuffer compositor runs after the level pass in
        // RenderGuiEvent.Post; no world-space draw is needed here.
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!CinematicBarsState.isActive()) {
            resetStencilState();
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        // When a screen is open, Pre renders below the screen widgets. Skip
        // this Post pass or the framebuffer replay would cover the inventory
        // and pause menu after they have been drawn.
        if (mc.screen != null) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        float p = CinematicBarsState.progress();
        int bar = Math.min(h / 2, Math.round(CinematicBarsState.width() * p));
        if (bar <= 0) return;

        // Draw bars first, then replay the captured entity/particle textures so
        // those objects remain visible over the letterbox.
        drawBars(graphics, w, h, bar, p);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        if (CinematicBarsFramebuffer.hasCapture()
            && (CinematicBarsState.keepEntities() || CinematicBarsState.keepParticles())) {
            if (CinematicBarsState.keepEntities()) CinematicBarsFramebuffer.compositeBars(bar);
            if (CinematicBarsState.keepParticles()) CinematicBarsFramebuffer.compositeParticles(bar);
        }
        if (stencilCompositePending) {
            stencilCompositePending = false;
            resetStencilState();
        }
    }

    /** Called from Screen.renderWithTooltip HEAD. The actual composite is
     * deferred until renderBackground has completed, which keeps the screen's
     * own panel/widgets above the filtered world. */
    public static void renderUnderScreen(GuiGraphics graphics) {
        // Kept as a separate hook so screens without a background can opt in
        // later; vanilla inventory/pause screens all call renderBackground.
    }

    /** Called after a screen background and before its widgets. */
    public static void compositeUnderScreen(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !CinematicBarsState.isActive()) return;
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        float p = CinematicBarsState.progress();
        int bar = Math.min(h / 2, Math.round(CinematicBarsState.width() * p));
        if (bar <= 0) return;
        // Screen backgrounds are queued in GuiGraphics' buffer source. Flush
        // them before drawing the compositor, otherwise the eventual end of
        // the screen render would paint the background back over the bars and
        // filtered entities.
        graphics.flush();
        drawBars(graphics, w, h, bar, p);
        // Fill calls are queued too; flush once more so the bars are actually
        // submitted before the entity texture is replayed above them.
        graphics.flush();
        if (!CinematicBarsFramebuffer.hasCapture()) return;
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        // Entities are replayed after the bars, but before screen widgets.
        // Thus filtered entities remain visible through the letterbox while
        // the GUI's own panels/buttons occlude them.
        if (CinematicBarsState.keepEntities()) CinematicBarsFramebuffer.compositeBars(bar);
        if (CinematicBarsState.keepParticles()) CinematicBarsFramebuffer.compositeParticles(bar);
    }

    /** Draw the final mask after world rendering, then replay only the selected
     * objects inside the letterbox regions. Scissoring prevents duplicate copies
     * outside the bars and using the event pose stack keeps transforms aligned. */
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        // AFTER_CUTOUT_BLOCKS is the last world stage before vanilla starts
        // rendering entities. Drawing here guarantees entities/particles are
        // visible above the bars without relying on an entity-call mixin.
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
            drawWorldBarsOnce();
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            CinematicBarsFramebuffer.endCapture();
            if (CinematicBarsState.keepParticles()) {
                // Keep the entity mask while preventing intervening terrain and
                // translucent passes from writing into it. ParticleEngine will
                // reopen stencil writes for its own pass.
                lockStencilBetweenPasses();
            } else {
                finishStencilBars();
            }
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            CinematicBarsFramebuffer.endCapture();
            if (CinematicBarsState.keepParticles()) finishStencilBars();
        }
        // Bars are composited in RenderGuiEvent.Post. No level-pass drawing is
        // performed because later terrain/translucent targets can overwrite it.
    }

    public static void beginStencilMarking() {
        // MainRenderTarget.enableStencil() is incompatible with several
        // 1.20.1 drivers ("Depth formats do not match") and can black out all
        // entity layers. Keep the safe GUI compositor active for now.
        return;
        /*
        // Stencil compositing is opt-in.  Keeping the test disabled by default
        // avoids altering the vanilla entity render state on drivers that do
        // not expose a usable stencil attachment.
        if (!ClientConfig.ENABLE_FRAMEBUFFER_FILTER.get()) {
            // A config reload can disable filtering while a previous frame
            // still had the stencil test active; tear it down immediately.
            resetStencilState();
            stencilUsable = false;
            return;
        }
        // Entity renderers assume the default white shader tint.  Restore it
        // before entering the native pass in case a previous compositor draw
        // left a black vertex tint bound on the render thread.
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        if (stencilActive) {
            // Re-open writes for the particle pass after AFTER_ENTITIES locked
            // the mask against later terrain writes.
            RenderSystem.stencilMask(1);
            RenderSystem.stencilFunc(GL11.GL_ALWAYS, 1, 1);
            RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);
            return;
        }
        if (!CinematicBarsState.isActive()
            || (!CinematicBarsState.keepEntities() && !CinematicBarsState.keepParticles())) return;
        Minecraft mc = Minecraft.getInstance();
        var target = mc.getMainRenderTarget();
        target.enableStencil();
        if (!target.isStencilEnabled()) {
            LOGGER.warn("[CinematicBars] stencil attachment unavailable; filtered bars disabled");
            return;
        }
        stencilUsable = true;
        RenderSystem.clearStencil(0);
        RenderSystem.clear(GL11.GL_STENCIL_BUFFER_BIT, Minecraft.ON_OSX);
        GL11.glEnable(GL11.GL_STENCIL_TEST);
        RenderSystem.stencilMask(1);
        RenderSystem.stencilFunc(GL11.GL_ALWAYS, 1, 1);
        RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);
        stencilActive = true;*/
    }

    public static void finishStencilBars() {
        return;
        /*
        if (!ClientConfig.ENABLE_FRAMEBUFFER_FILTER.get()) {
            resetStencilState();
            return;
        }
        if (!stencilActive) return;
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getWidth();
        int h = mc.getWindow().getHeight();
        int bar = Math.min(h / 2, Math.round(CinematicBarsState.width() * CinematicBarsState.progress()));
        if (bar > 0) {
            // Draw the bars now, while NOTEQUAL preserves fragments written by
            // entities/particles.  Leaving this test enabled until the GUI
            // event clips all subsequent world passes to the bar regions.
            RenderSystem.stencilMask(0);
            RenderSystem.stencilFunc(GL11.GL_NOTEQUAL, 1, 1);
            drawBarsWorld(w, h, bar, CinematicBarsState.progress());
            worldBarsDrawn = true;
            resetStencilState();
        } else {
            resetStencilState();
        }
        stencilActive = false;*/
    }

    private static void lockStencilBetweenPasses() {
        if (!stencilActive) return;
        RenderSystem.stencilMask(0);
        RenderSystem.stencilFunc(GL11.GL_ALWAYS, 1, 1);
        RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
    }

    private static void resetStencilState() {
        if (stencilCompositePending || stencilActive || stencilUsable) {
            GL11.glDisable(GL11.GL_STENCIL_TEST);
            RenderSystem.stencilMask(0xFF);
            RenderSystem.stencilFunc(GL11.GL_ALWAYS, 0, 0xFF);
            RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
        }
        stencilCompositePending = false;
        stencilActive = false;
    }

    private static void drawBarsStencilGui(GuiGraphics g, int w, int h, int bar, float progress) {
        // GuiGraphics uses the native framebuffer coordinates; stencil test
        // remains active so pixels marked by entities/particles are preserved.
        drawBars(g, w, h, bar, progress);
        RenderSystem.stencilMask(0xFF);
        RenderSystem.stencilFunc(GL11.GL_ALWAYS, 0, 0xFF);
        RenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
    }

    private static void drawBars(GuiGraphics g, int w, int h, int bar, float progress) {
        int alpha = CinematicBarsState.mode() == CinematicBarsState.FadeMode.TRANSPARENT
            ? Math.min(255, Math.max(0, Math.round(255f * progress))) : 255;

        int color = alpha << 24;
        switch (CinematicBarsState.mode()) {
            case TRANSPARENT, VERTICAL_SLIDE -> {
                g.fill(0, 0, w, bar, color);
                g.fill(0, h - bar, w, h, color);
            }
            case HORIZONTAL_SLIDE -> {
                int visible = Math.round(w * progress);
                int left = (w - visible) / 2;
                g.fill(left, 0, left + visible, bar, color);
                g.fill(left, h - bar, left + visible, h, color);
            }
        }
    }

    public static void drawBarsWorld(int width, int height, int bar, float progress) {
        // LevelRenderer uses the normal OpenGL viewport here; draw in clip-space
        // coordinates so the mask is independent of GUI/framebuffer scaling.
        float left = -1f, right = 1f;
        float top = 1f, bottom = 1f - 2f * bar / (float) height;
        float bottomTop = -1f + 2f * bar / (float) height;
        float bottomEdge = -1f;
        if (CinematicBarsState.mode() == CinematicBarsState.FadeMode.HORIZONTAL_SLIDE) {
            left = -progress;
            right = progress;
        }
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.setIdentity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new org.joml.Matrix4f(),
            com.mojang.blaze3d.vertex.VertexSorting.ORTHOGRAPHIC_Z);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int alpha = CinematicBarsState.mode() == CinematicBarsState.FadeMode.TRANSPARENT
            ? Math.min(255, Math.max(0, Math.round(255f * progress))) : 255;
        quad(b, left, top, right, bottom, alpha);
        quad(b, left, bottomTop, right, bottomEdge, alpha);
        BufferUploader.drawWithShader(b.end());
        // Position-color bars use black vertex colors; reset the global tint
        // so Gecko/vanilla entity renderers cannot inherit a black multiplier.
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.restoreProjectionMatrix();
        modelView.popPose();
        RenderSystem.applyModelViewMatrix();
    }

    private static void quad(BufferBuilder b, float x1, float y1, float x2, float y2, int alpha) {
        b.vertex(x1, y1, 0).color(0, 0, 0, alpha).endVertex();
        b.vertex(x2, y1, 0).color(0, 0, 0, alpha).endVertex();
        b.vertex(x2, y2, 0).color(0, 0, 0, alpha).endVertex();
        b.vertex(x1, y2, 0).color(0, 0, 0, alpha).endVertex();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        resetStencilState();
        stencilUsable = false;
        CinematicBarsState.clear();
    }

    @SubscribeEvent
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        resetStencilState();
        stencilUsable = false;
        CinematicBarsState.clear();
    }
}
