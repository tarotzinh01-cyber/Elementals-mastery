package com.elementalmastery.network;

import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.element.ElementPower;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record C2SUnlockPowerPacket(int tier) {

    public static void encode(C2SUnlockPowerPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.tier);
    }

    public static C2SUnlockPowerPacket decode(FriendlyByteBuf buf) {
        return new C2SUnlockPowerPacket(buf.readVarInt());
    }

    public static void handle(C2SUnlockPowerPacket msg, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) {
            return;
        }
        player.getCapability(ModCapabilities.ELEMENTAL_DATA).ifPresent(data -> {
            ElementPower power = ElementPower.of(data.getElement(), msg.tier);
            if (power == null || !data.canUnlock(power)) {
                return;
            }
            data.unlock(power);
            ModMessages.sync(player);
            player.sendSystemMessage(Component.translatable("message.elementalmastery.unlocked",
                    power.getDisplayName()).withStyle(ChatFormatting.GREEN));
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                    SoundSource.PLAYERS, 1.0F, 1.0F);

            ElementPower next = ElementPower.of(data.getElement(), msg.tier + 1);
            if (next != null && data.canUnlock(next)) {
                player.displayClientMessage(Component.translatable("message.elementalmastery.power_available",
                        next.getDisplayName()).withStyle(ChatFormatting.GOLD), true);
            }
        });
    }
}
