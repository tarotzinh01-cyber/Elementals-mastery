package com.elementalmastery.command;

import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.ModMessages;
import com.elementalmastery.power.PowerExecutor;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;

public final class ElementCommand {

    private ElementCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("elemento")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .then(Commands.argument("elemento", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(ElementType.values()).map(ElementType::getCommandName),
                                                builder))
                                        .executes(ElementCommand::setElement)))));
    }

    private static int setElement(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "jogador");
        String name = StringArgumentType.getString(context, "elemento");
        ElementType type = ElementType.byCommandName(name);
        if (type == null) {
            context.getSource().sendFailure(
                    Component.translatable("command.elementalmastery.invalid", name));
            return 0;
        }
        target.getCapability(ModCapabilities.ELEMENTAL_DATA).ifPresent(data -> {
            data.reset(type);
            PowerExecutor.clearCooldowns(target.getUUID());
            ModMessages.sync(target);
            context.getSource().sendSuccess(() -> Component.translatable("command.elementalmastery.set",
                    target.getDisplayName(), type.getDisplayName()), true);
            target.sendSystemMessage(Component.translatable("message.elementalmastery.received",
                    type.getDisplayName()));
        });
        return 1;
    }
}
