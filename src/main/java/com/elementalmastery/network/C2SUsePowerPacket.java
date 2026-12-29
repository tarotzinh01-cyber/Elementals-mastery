package com.elementalmastery.network;

import com.elementalmastery.power.PowerExecutor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record C2SUsePowerPacket(int tier) {

    public static void encode(C2SUsePowerPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.tier);
    }

    public static C2SUsePowerPacket decode(FriendlyByteBuf buf) {
        return new C2SUsePowerPacket(buf.readVarInt());
    }

    public static void handle(C2SUsePowerPacket msg, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            PowerExecutor.tryUse(player, msg.tier);
        }
    }
}
