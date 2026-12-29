package com.elementalmastery.capability;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;

public enum StatType {
    MAGIC_POWER,
    VITALITY,
    AGILITY,
    MANA;

    public static final int MAX_POINTS = 50;

    public MutableComponent displayName() {
        return Component.translatable("stat.elementalmastery." + name().toLowerCase(Locale.ROOT));
    }

    public static StatType byIndex(int index) {
        return index >= 0 && index < values().length ? values()[index] : null;
    }
}
