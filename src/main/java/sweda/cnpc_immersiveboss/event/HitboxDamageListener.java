package sweda.cnpc_immersiveboss.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import noppes.npcs.entity.EntityNPCInterface;
import sweda.cnpc_immersiveboss.api.IOBBHolder;
import sweda.cnpc_immersiveboss.network.NetworkHandler;
import sweda.cnpc_immersiveboss.network.packet.SyncDamageParticlePacket;

/**
 * Syncs damage particles at the recorded hitbox. The last hitbox name stays
 * available to scripts until another hit replaces it or a script clears it.
 * <p>
 * Hitbox detection (melee raycast) now runs in
 * {@code MixinEntityNPCInterface.cnpc_multihitbox$detectHitboxHead}
 * at the HEAD of {@code EntityNPCInterface.hurt()}, BEFORE CNPC
 * dispatches its {@code NpcEvent.DamagedEvent} to scripts.
 * <p>
 * The hitbox name is made available to scripts via {@code e.hitboxName}
 * in the {@code damaged(e)} handler — no {@code ImmersiveBossAPI} call needed.
 */
public class HitboxDamageListener {

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof EntityNPCInterface)) return;
        if (!(entity instanceof IOBBHolder holder)) return;

        String hitboxName = holder.cnpc_immersiveboss$getLastHitboxName();
        if (!event.isCanceled() && event.getAmount() > 0.0F && hitboxName != null
            && !hitboxName.isEmpty() && !entity.level().isClientSide) {
            NetworkHandler.sendToTrackingAndSelf(entity,
                new SyncDamageParticlePacket(entity.getId(), hitboxName));
        }

        holder.cnpc_immersiveboss$clearPendingHitboxName();
    }
}
