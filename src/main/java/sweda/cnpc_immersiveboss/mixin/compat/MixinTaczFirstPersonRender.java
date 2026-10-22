package sweda.cnpc_immersiveboss.mixin.compat;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderHandEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sweda.cnpc_immersiveboss.client.ThrowClientState;

/** Skips TaCZ's custom first-person gun renderer while the player is being thrown. */
@Pseudo
@Mixin(targets = "com.tacz.guns.client.event.FirstPersonRenderEvent", remap = false)
public abstract class MixinTaczFirstPersonRender {
    @Inject(method = "onRenderHand(Lnet/minecraftforge/client/event/RenderHandEvent;)V",
        at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void cnpc_immersiveboss$hideThrowVictimGun(
            RenderHandEvent event, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
            && ThrowClientState.isActiveForTarget(minecraft.player.getId())) {
            ci.cancel();
        }
    }
}
