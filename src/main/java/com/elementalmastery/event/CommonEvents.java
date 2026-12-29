package com.elementalmastery.event;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.ElementalDataProvider;
import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.command.ElementCommand;
import com.elementalmastery.element.ElementPower;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.ModMessages;
import com.elementalmastery.power.PowerExecutor;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID)
public final class CommonEvents {

    private CommonEvents() {
    }

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            ElementalDataProvider provider = new ElementalDataProvider();
            event.addCapability(new ResourceLocation(ElementalMastery.MOD_ID, "elemental_data"), provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        original.getCapability(ModCapabilities.ELEMENTAL_DATA).ifPresent(oldData ->
                event.getEntity().getCapability(ModCapabilities.ELEMENTAL_DATA).ifPresent(newData ->
                        newData.load(oldData.save())));
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModMessages.sync(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModMessages.sync(player);
        }
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModMessages.sync(player);
        }
    }

    // Prioridade baixa: se outro mod cancelar a morte, o abate não conta
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Monster monster)) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker == null) {
            // Mortes por queimadura não têm atacante direto
            attacker = monster.getKillCredit();
        }
        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }
        player.getCapability(ModCapabilities.ELEMENTAL_DATA).ifPresent(data -> {
            if (data.getElement() == ElementType.NONE) {
                return;
            }
            data.setKills(data.getKills() + 1);
            ModMessages.sync(player);
            for (int tier = 1; tier <= 3; tier++) {
                ElementPower power = ElementPower.of(data.getElement(), tier);
                if (power != null && data.getKills() == power.getRequiredKills() && data.canUnlock(power)) {
                    player.displayClientMessage(Component.translatable("message.elementalmastery.power_available",
                            power.getDisplayName()).withStyle(ChatFormatting.GOLD), true);
                }
            }
        });
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        ElementCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PowerExecutor.clearAll();
    }
}
