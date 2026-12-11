package com.vampireboss.network;

import com.vampireboss.VampireBossMod;
import com.vampireboss.event.VampirePlayerEvents;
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
            new ResourceLocation(VampireBossMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.messageBuilder(WingFlapPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(WingFlapPacket::encode)
                .decoder(WingFlapPacket::decode)
                .consumerMainThread(WingFlapPacket::handle)
                .add();
    }

    public static class WingFlapPacket {
        public WingFlapPacket() {
        }

        public static void encode(WingFlapPacket msg, FriendlyByteBuf buf) {
        }

        public static WingFlapPacket decode(FriendlyByteBuf buf) {
            return new WingFlapPacket();
        }

        public static void handle(WingFlapPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                VampirePlayerEvents.triggerWingFlap(player);
            }
            ctx.setPacketHandled(true);
        }
    }
}
