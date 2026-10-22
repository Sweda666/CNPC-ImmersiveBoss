package sweda.cnpc_immersiveboss.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sweda.cnpc_immersiveboss.entity.NpcDashManager;
import sweda.cnpc_immersiveboss.entity.NpcOrbitManager;

/** Prevents native travel input from being added to scripted NPC movement. */
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
    @ModifyVariable(method = "travel", at = @At("HEAD"), argsOnly = true,
        ordinal = 0)
    private Vec3 cnpc_immersiveboss$filterScriptMovement(Vec3 input) {
        if ((Object) this instanceof EntityNPCInterface npc) {
            NpcDashManager.prepare(npc);
            NpcOrbitManager.prepare(npc);
            if (NpcDashManager.isDashing(npc) || NpcOrbitManager.isOrbiting(npc)) {
                return Vec3.ZERO;
            }
        }
        return input;
    }
}
