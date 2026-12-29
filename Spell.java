package com.elementalmastery.spell;

import com.elementalmastery.element.ElementType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public enum Spell {
    ICE_LANCE(ElementType.ICE, 1, 20, 40),
    FROZEN_PRISON(ElementType.ICE, 2, 35, 240),
    BLIZZARD(ElementType.ICE, 3, 60, 500),

    FIREBALL(ElementType.FIRE, 1, 20, 40),
    FLAME_BURST(ElementType.FIRE, 2, 35, 160),
    FIRE_AURA(ElementType.FIRE, 3, 55, 500),

    LIGHTNING_STRIKE(ElementType.LIGHTNING, 1, 25, 60),
    ELECTRIC_DASH(ElementType.LIGHTNING, 2, 30, 120),
    THUNDERSTORM(ElementType.LIGHTNING, 3, 70, 600),

    QUICK_HEAL(ElementType.NATURE, 1, 25, 160),
    VINE_PRISON(ElementType.NATURE, 2, 35, 240),
    THORNS(ElementType.NATURE, 3, 50, 500),

    SHORT_TELEPORT(ElementType.VOID, 1, 20, 80),
    VOID_BLAST(ElementType.VOID, 2, 35, 140),
    BLACK_HOLE(ElementType.VOID, 3, 70, 600);

    private final ElementType element;
    private final int tier;
    private final int manaCost;
    private final int cooldown;

    Spell(ElementType element, int tier, int manaCost, int cooldown) {
        this.element = element;
        this.tier = tier;
        this.manaCost = manaCost;
        this.cooldown = cooldown;
    }

    public ElementType element() {
        return element;
    }

    public int tier() {
        return tier;
    }

    public int manaCost() {
        return manaCost;
    }

    /** Tempo de recarga em ticks. */
    public int cooldown() {
        return cooldown;
    }

    public int requiredKills() {
        return switch (tier) {
            case 2 -> 10;
            case 3 -> 30;
            default -> 0;
        };
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Spell previous() {
        for (Spell spell : values()) {
            if (spell.element == element && spell.tier == tier - 1) {
                return spell;
            }
        }
        return null;
    }

    public MutableComponent displayName() {
        return Component.translatable("spell.elementalmastery." + id());
    }

    public MutableComponent description() {
        return Component.translatable("spell.elementalmastery." + id() + ".desc");
    }

    public static Spell byId(String id) {
        for (Spell spell : values()) {
            if (spell.id().equals(id)) {
                return spell;
            }
        }
        return null;
    }

    public static Spell byIndex(int index) {
        return index >= 0 && index < values().length ? values()[index] : null;
    }

    public static List<Spell> of(ElementType element) {
        List<Spell> list = new ArrayList<>();
        for (Spell spell : values()) {
            if (spell.element == element) {
                list.add(spell);
            }
        }
        return list;
    }
}
