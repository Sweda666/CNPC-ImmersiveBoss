package sweda.cnpc_immersiveboss.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.function.Supplier;

/** Starts a cinematic letterbox timeline for one client. */
public final class SyncCinematicBarsPacket {
    private final int mode, fadeIn, hold, fadeOut, width;
    private final boolean entities, particles;

    public SyncCinematicBarsPacket(int mode, int fadeIn, int hold,
                                   int fadeOut, int width, boolean entities, boolean particles) {
        this.mode = mode; this.fadeIn = fadeIn; this.hold = hold;
        this.fadeOut = fadeOut; this.width = width; this.entities = entities; this.particles = particles;
    }
    public static void encode(SyncCinematicBarsPacket p, FriendlyByteBuf b) {
        b.writeVarInt(p.mode); b.writeVarInt(p.fadeIn); b.writeVarInt(p.hold);
        b.writeVarInt(p.fadeOut); b.writeVarInt(p.width); b.writeBoolean(p.entities); b.writeBoolean(p.particles);
    }
    public static SyncCinematicBarsPacket decode(FriendlyByteBuf b) {
        int m = b.readVarInt();
        return new SyncCinematicBarsPacket(m, b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readBoolean());
    }
    public static void handle(SyncCinematicBarsPacket p, Supplier<NetworkEvent.Context> c) {
        c.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            int m = Math.max(0, Math.min(p.mode, 2));
            sweda.cnpc_immersiveboss.client.CinematicBarsState.start(
                sweda.cnpc_immersiveboss.client.CinematicBarsState.FadeMode.values()[m],
                p.fadeIn, p.hold, p.fadeOut, p.width, p.entities, p.particles);
        }));
        c.get().setPacketHandled(true);
    }
}
