package com.elementalmastery.client;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.client.screen.ElementalTreeScreen;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.C2SUsePowerPacket;
import com.elementalmastery.network.ModMessages;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID, value = Dist.CLIENT)
public final class ClientForgeEvents {

    private ClientForgeEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.player == null) {
            return;
        }
        while (ModKeyBindings.OPEN_TREE.consumeClick()) {
            if (ClientElementalData.get().getElement() == ElementType.NONE) {
                minecraft.player.displayClientMessage(Component.translatable("message.elementalmastery.no_element")
                        .withStyle(ChatFormatting.RED), true);
            } else {
                minecraft.setScreen(new ElementalTreeScreen());
            }
        }
        while (ModKeyBindings.POWER_1.consumeClick()) {
            ModMessages.sendToServer(new C2SUsePowerPacket(1));
        }
        while (ModKeyBindings.POWER_2.consumeClick()) {
            ModMessages.sendToServer(new C2SUsePowerPacket(2));
        }
        while (ModKeyBindings.POWER_3.consumeClick()) {
            ModMessages.sendToServer(new C2SUsePowerPacket(3));
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientElementalData.clear();
    }
}
