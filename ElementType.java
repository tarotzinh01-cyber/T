package com.elementalmastery.element;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;

public enum ElementType {
    NONE("nenhum", 0xAAAAAA),
    ICE("gelo", 0x7FD8FF),
    FIRE("fogo", 0xFF6A2A),
    LIGHTNING("raio", 0xFFE14A),
    NATURE("natureza", 0x5BD65B),
    VOID("void", 0xB366FF);

    private final String commandName;
    private final int color;

    ElementType(String commandName, int color) {
        this.commandName = commandName;
        this.color = color;
    }

    public String commandName() {
        return commandName;
    }

    public int color() {
        return color;
    }

    public MutableComponent displayName() {
        return Component.translatable("element.elementalmastery." + name().toLowerCase(Locale.ROOT))
                .withStyle(style -> style.withColor(color));
    }

    public static ElementType byName(String name) {
        for (ElementType type : values()) {
            if (type.name().equalsIgnoreCase(name)) {
                return type;
            }
        }
        return NONE;
    }

    public static ElementType byCommandName(String name) {
        for (ElementType type : values()) {
            if (type.commandName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
