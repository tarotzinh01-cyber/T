package com.elementalmastery.client;

import com.elementalmastery.spell.Spell;
import net.minecraft.client.gui.GuiGraphics;

/** Ícones pixel art 8x8 desenhados por código, sem ficheiros de textura. */
public final class SpellIcons {
    private SpellIcons() {
    }

    public static void draw(GuiGraphics graphics, Spell spell, int x, int y, int scale, boolean dimmed) {
        String[] rows = pattern(spell);
        int color = dimmed ? 0xFF555555 : 0xFF000000 | spell.element().color();
        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < rows[row].length(); column++) {
                char pixel = rows[row].charAt(column);
                if (pixel != '.') {
                    int left = x + column * scale;
                    int top = y + row * scale;
                    int shade = pixel == 'o' && !dimmed ? 0xFFFFFFFF : color;
                    graphics.fill(left, top, left + scale, top + scale, shade);
                }
            }
        }
    }

    private static String[] pattern(Spell spell) {
        return switch (spell) {
            case ICE_LANCE -> new String[]{"......oo", ".....ooX", "....XoX.", "...XoX..", "X.XoX...", ".XoX....", ".XX.....", "X..X...."};
            case FROZEN_PRISON -> new String[]{"XXXXXXXX", "X.X..X.X", "X.XooX.X", "X.ooooX.", "X.XooX.X", "X.XooX.X", "X.X..X.X", "XXXXXXXX"};
            case BLIZZARD -> new String[]{"X..X..X.", ".X.o.X..", "..XoX...", "XoooooX.", "..XoX..X", ".X.o.X..", "X..X..X.", ".X....X."};
            case FIREBALL -> new String[]{"X.......", ".X.X....", "..XXXX..", ".XXooXX.", "..XooooX", "..XooooX", "...XooX.", "....XX.."};
            case FLAME_BURST -> new String[]{"X..XX..X", ".X.XX.X.", "..XooX..", "XXooooXX", "XXooooXX", "..XooX..", ".X.XX.X.", "X..XX..X"};
            case FIRE_AURA -> new String[]{"...X....", "..XX.X..", "..XXXX..", ".XXoXXX.", "XXooXoXX", "XXooooXX", ".XooooX.", "..XXXX.."};
            case LIGHTNING_STRIKE -> new String[]{"....XXX.", "...XoX..", "..XoX...", ".XooXXX.", ".XXXooX.", "...XoX..", "..XoX...", "..XX...."};
            case ELECTRIC_DASH -> new String[]{"........", "XXXX.X..", ".....XX.", "XXXXXooX", "XXXXXooX", ".....XX.", "XXXX.X..", "........"};
            case THUNDERSTORM -> new String[]{"..XXXX..", ".XXXXXX.", "XXXXXXXX", "XXXXXXXX", "..o...o.", ".oo..oo.", "..o...o.", ".o...o.."};
            case QUICK_HEAL -> new String[]{"..XXXX..", "..XooX..", "XXXooXXX", "XooooooX", "XooooooX", "XXXooXXX", "..XooX..", "..XXXX.."};
            case VINE_PRISON -> new String[]{"X..X..X.", "XX.X.XX.", ".X.XXX..", ".XXX.X..", "..X..XX.", ".XX...X.", ".X...XX.", "XXXXXXXX"};
            case THORNS -> new String[]{"...o....", "o..X..o.", ".X.X.X..", "..XXX...", "oXXXXXXo", "..XXX...", ".X.X.X..", "o..o..o."};
            case SHORT_TELEPORT -> new String[]{"XX......", "X..X....", "....X...", "XXXXXX..", "....X.oo", "...X.o.o", ".....o.o", "......oo"};
            case VOID_BLAST -> new String[]{"......XX", "....XX..", "..XXoooo", "XXoooooo", "XXoooooo", "..XXoooo", "....XX..", "......XX"};
            case BLACK_HOLE -> new String[]{"..XXXX..", ".X....X.", "X..oo..X", "X.o..o.X", "X.o..o..", "X..oo..X", ".X....X.", "..XXXX.."};
        };
    }
}
