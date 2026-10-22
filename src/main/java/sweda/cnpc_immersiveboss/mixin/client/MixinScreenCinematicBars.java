package sweda.cnpc_immersiveboss.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sweda.cnpc_immersiveboss.client.CinematicBarsClientEvents;

/**
 * Hooks screen rendering so the cinematic pass can run after a screen's
 * background but before its widgets. A screen's render method is dispatched
 * from {@code renderWithTooltip}; the background tail is the useful ordering
 * point for vanilla inventory and pause screens.
 */
@Mixin(value = Screen.class)
public abstract class MixinScreenCinematicBars {
    @Inject(method = "renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), require = 0)
    private void cnpc_immersiveboss$cinematicBeforeScreen(GuiGraphics graphics, int mouseX, int mouseY,
                                                           float partialTick, CallbackInfo ci) {
        CinematicBarsClientEvents.renderUnderScreen(graphics);
    }

    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("TAIL"), require = 0)
    private void cnpc_immersiveboss$cinematicAfterBackground(GuiGraphics graphics, CallbackInfo ci) {
        CinematicBarsClientEvents.compositeUnderScreen(graphics);
    }
}
