package com.hussain.rocketmod.network;

import com.hussain.rocketmod.RocketMod;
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
        new ResourceLocation(RocketMod.MOD_ID, "main"),
        () -> PROTOCOL,
        PROTOCOL::equals,
        PROTOCOL::equals
    );

    public static void register() {
        CHANNEL.messageBuilder(LaunchPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder(LaunchPacket::encode)
            .decoder(LaunchPacket::decode)
            .consumerMainThread(LaunchPacket::handle)
            .add();
    }

    public record LaunchPacket(BlockPos pos, int x, int y, int z) {
        public static void encode(LaunchPacket msg, FriendlyByteBuf buf) {
            buf.writeBlockPos(msg.pos);
            buf.writeInt(msg.x);
            buf.writeInt(msg.y);
            buf.writeInt(msg.z);
        }

        public static LaunchPacket decode(FriendlyByteBuf buf) {
            return new LaunchPacket(buf.readBlockPos(), buf.readInt(), buf.readInt(), buf.readInt());
        }

        public static void handle(LaunchPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer sender = ctx.get().getSender();
                if (sender != null) {
                    RocketMod.triggerLaunchFromPad(sender, msg.pos, msg.x, msg.y, msg.z);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
