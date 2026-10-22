package sweda.cnpc_immersiveboss.mixin;

import net.minecraft.world.entity.Mob;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sweda.cnpc_immersiveboss.entity.NpcDashManager;
import sweda.cnpc_immersiveboss.entity.NpcOrbitManager;

/** Releases navigation input after AI controls, before jumping and travel. */
@Mixin(Mob.class)
public abstract class MixinMob {
    @Inject(method = "serverAiStep", at = @At("TAIL"))
    private void cnpc_immersiveboss$prepareScriptMovement(CallbackInfo ci) {
        if ((Object) this instanceof EntityNPCInterface npc) {
            NpcDashManager.prepare(npc);
            NpcOrbitManager.prepare(npc);
        }
    }
}
