package com.elementalmastery.command;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.ModNetwork;
import com.elementalmastery.progression.AttributeHelper;
import com.elementalmastery.spell.SpellTickManager;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;

@Mod.EventBusSubscriber(modid = ElementalMastery.MODID)
public final class ElementCommand {
    private ElementCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("elemento")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .then(Commands.argument("elemento", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(ElementType.values()).map(ElementType::commandName),
                                                builder))
                                        .executes(ElementCommand::setElement)))));
    }

    private static int setElement(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(context, "jogador");
        String name = StringArgumentType.getString(context, "elemento");
        ElementType element = ElementType.byCommandName(name);
        if (element == null) {
            context.getSource().sendFailure(
                    Component.translatable("command.elementalmastery.unknown_element", name));
            return 0;
        }
        ModCapabilities.get(target).ifPresent(data -> {
            SpellTickManager.clear(target);
            data.initialize(element);
            AttributeHelper.apply(target, data);
            ModNetwork.sync(target);
            target.displayClientMessage(
                    Component.translatable("message.elementalmastery.awakened", element.displayName()), true);
        });
        context.getSource().sendSuccess(() -> Component.translatable("command.elementalmastery.set",
                target.getDisplayName(), element.displayName()), true);
        return 1;
    }
}
