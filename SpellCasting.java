package com.elementalmastery.spell;

import com.elementalmastery.capability.IElementalData;
import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class SpellCasting {
    private SpellCasting() {
    }

    public static void tryCast(ServerPlayer player, int slot) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        ModCapabilities.get(player).ifPresent(data -> cast(player, data, slot));
    }

    private static void cast(ServerPlayer player, IElementalData data, int slot) {
        if (data.getElement() == ElementType.NONE) {
            fail(player, Component.translatable("message.elementalmastery.no_element"));
            return;
        }
        data.setSelectedSlot(slot);
        Spell spell = data.getSlot(data.getSelectedSlot());
        if (spell == null) {
            fail(player, Component.translatable("message.elementalmastery.empty_slot"));
        } else if (spell.element() != data.getElement() || !data.isUnlocked(spell)) {
            fail(player, Component.translatable("message.elementalmastery.locked"));
        } else if (data.getCooldown(spell) > 0) {
            fail(player, Component.translatable("message.elementalmastery.cooldown",
                    (data.getCooldown(spell) + 19) / 20));
        } else if (data.getMana() < spell.manaCost()) {
            fail(player, Component.translatable("message.elementalmastery.no_mana"));
        } else if (SpellEffects.execute(player, spell, data.getPowerMultiplier())) {
            data.setMana(data.getMana() - spell.manaCost());
            data.setCooldown(spell, spell.cooldown());
        }
        ModNetwork.sync(player);
    }

    private static void fail(ServerPlayer player, Component message) {
        player.displayClientMessage(message.copy().withStyle(ChatFormatting.RED), true);
    }
}
