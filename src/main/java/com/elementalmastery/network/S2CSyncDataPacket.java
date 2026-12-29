package com.elementalmastery.network;

import com.elementalmastery.client.ClientElementalData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record S2CSyncDataPacket(CompoundTag tag) {

    public static void encode(S2CSyncDataPacket msg, FriendlyByteBuf buf) {
        buf.writeNbt(msg.tag);
    }

    public static S2CSyncDataPacket decode(FriendlyByteBuf buf) {
        return new S2CSyncDataPacket(buf.readNbt());
    }

    public static void handle(S2CSyncDataPacket msg, Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientElementalData.update(msg.tag));
    }
}
