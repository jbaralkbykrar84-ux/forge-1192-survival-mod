package com.hussain.orbitalstrike.network;

import com.hussain.orbitalstrike.OrbitalStrikeMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        ResourceLocation.fromNamespaceAndPath(OrbitalStrikeMod.MOD_ID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
    );
    public static void register() {
        CHANNEL.messageBuilder(LaunchPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder(LaunchPacket::encode).decoder(LaunchPacket::decode).consumerMainThread(LaunchPacket::handle).add();
    }
    public record LaunchPacket(BlockPos pos, int x, int y, int z) {
        public static void encode(LaunchPacket m, FriendlyByteBuf b) { b.writeBlockPos(m.pos); b.writeInt(m.x); b.writeInt(m.y); b.writeInt(m.z); }
        public static LaunchPacket decode(FriendlyByteBuf b) { return new LaunchPacket(b.readBlockPos(), b.readInt(), b.readInt(), b.readInt()); }
        public static void handle(LaunchPacket m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer s = ctx.get().getSender();
                if (s != null) OrbitalStrikeMod.triggerLaunchFromPad(s, m.pos, m.x, m.y, m.z);
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
