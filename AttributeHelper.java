package com.elementalmastery.progression;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.IElementalData;
import com.elementalmastery.capability.StatType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public final class AttributeHelper {
    private static final UUID HEALTH_ID = UUID.fromString("5f0c2a9e-6f1b-4c57-9a57-1d2b8a3c4e01");
    private static final UUID SPEED_ID = UUID.fromString("5f0c2a9e-6f1b-4c57-9a57-1d2b8a3c4e02");
    private static final UUID ATTACK_ID = UUID.fromString("5f0c2a9e-6f1b-4c57-9a57-1d2b8a3c4e03");

    private AttributeHelper() {
    }

    public static void apply(ServerPlayer player, IElementalData data) {
        set(player, Attributes.MAX_HEALTH, HEALTH_ID,
                data.getStat(StatType.VITALITY) * 2.0D, AttributeModifier.Operation.ADDITION);
        set(player, Attributes.MOVEMENT_SPEED, SPEED_ID,
                data.getStat(StatType.AGILITY) * 0.01D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        set(player, Attributes.ATTACK_SPEED, ATTACK_ID,
                data.getStat(StatType.AGILITY) * 0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void set(ServerPlayer player, Attribute attribute, UUID id, double amount,
                            AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        if (amount != 0.0D) {
            instance.addPermanentModifier(
                    new AttributeModifier(id, ElementalMastery.MODID + " stat", amount, operation));
        }
    }
}
