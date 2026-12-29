package com.elementalmastery.progression;

import com.elementalmastery.capability.IElementalData;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class Progression {
    public static final int MAX_LEVEL = 50;

    private Progression() {
    }

    /** Abates totais para chegar a um nível: 0, 5, 15, 30, 50... */
    public static int killsForLevel(int level) {
        return 5 * (level - 1) * level / 2;
    }

    public static void addKill(ServerPlayer player, IElementalData data) {
        if (data.getElement() == ElementType.NONE) {
            return;
        }
        data.setKills(data.getKills() + 1);

        boolean levelUp = false;
        while (data.getLevel() < MAX_LEVEL && data.getKills() >= killsForLevel(data.getLevel() + 1)) {
            data.setLevel(data.getLevel() + 1);
            data.setStatPoints(data.getStatPoints() + 3);
            data.setSkillPoints(data.getSkillPoints() + 1);
            levelUp = true;
        }
        boolean newNode = data.getKills() == 10 || data.getKills() == 30;

        if (levelUp || newNode) {
            MutableComponent message = Component.literal("《 ").withStyle(ChatFormatting.AQUA);
            if (levelUp) {
                message.append(Component.translatable("message.elementalmastery.level_up",
                        data.getElement().displayName(), data.getLevel()));
            }
            if (newNode) {
                if (levelUp) {
                    message.append(Component.literal(" | "));
                }
                message.append(Component.translatable("message.elementalmastery.new_node")
                        .withStyle(ChatFormatting.GOLD));
            }
            message.append(Component.literal(" 》"));
            player.displayClientMessage(message, true);
            player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.2F);
        }
        ModNetwork.sync(player);
    }
}
