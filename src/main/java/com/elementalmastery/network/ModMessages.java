package com.elementalmastery.network;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.ModCapabilities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModMessages {

    private static final String PROTOCOL = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ElementalMastery.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private ModMessages() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(S2CSyncDataPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CSyncDataPacket::encode)
                .decoder(S2CSyncDataPacket::decode)
                .consumerMainThread(S2CSyncDataPacket::handle)
                .add();
        CHANNEL.messageBuilder(C2SUnlockPowerPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SUnlockPowerPacket::encode)
                .decoder(C2SUnlockPowerPacket::decode)
                .consumerMainThread(C2SUnlockPowerPacket::handle)
                .add();
        CHANNEL.messageBuilder(C2SUsePowerPacket.class, id, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SUsePowerPacket::encode)
                .decoder(C2SUsePowerPacket::decode)
                .consumerMainThread(C2SUsePowerPacket::handle)
                .add();
    }

    public static void sync(ServerPlayer player) {
        player.getCapability(ModCapabilities.ELEMENTAL_DATA).ifPresent(data ->
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new S2CSyncDataPacket(data.save())));
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}
