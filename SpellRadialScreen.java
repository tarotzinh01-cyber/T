package com.elementalmastery.client.screen;

import com.elementalmastery.capability.IElementalData;
import com.elementalmastery.client.ClientElementalData;
import com.elementalmastery.client.ClientInputEvents;
import com.elementalmastery.client.ElementalHud;
import com.elementalmastery.client.ModKeyBindings;
import com.elementalmastery.spell.Spell;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Seletor rápido: slot 1 em cima e os restantes no sentido horário. */
public class SpellRadialScreen extends Screen {
    private static final int[][] OFFSETS = {{0, -40}, {40, 0}, {0, 40}, {-40, 0}};
    private int hovered = -1;

    public SpellRadialScreen() {
        super(Component.translatable("screen.elementalmastery.radial"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        IElementalData data = ClientElementalData.get();
        int centerX = width / 2;
        int centerY = height / 2;
        int dx = mouseX - centerX;
        int dy = mouseY - centerY;
        if (dx * dx + dy * dy < 144) {
            hovered = -1;
        } else if (Math.abs(dx) > Math.abs(dy)) {
            hovered = dx > 0 ? 1 : 3;
        } else {
            hovered = dy > 0 ? 2 : 0;
        }

        graphics.fill(centerX - 66, centerY - 66, centerX + 66, centerY + 66, 0x70000000);
        for (int slot = 0; slot < IElementalData.SLOT_COUNT; slot++) {
            int x = centerX + OFFSETS[slot][0] - 11;
            int y = centerY + OFFSETS[slot][1] - 11;
            boolean active = hovered == -1 ? slot == data.getSelectedSlot() : slot == hovered;
            ElementalHud.drawSlot(graphics, font, data, slot, x, y, active);
        }
        Spell spell = data.getSlot(hovered == -1 ? data.getSelectedSlot() : hovered);
        if (spell != null) {
            graphics.drawCenteredString(font, spell.displayName(), centerX, centerY + 72,
                    spell.element().color());
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void tick() {
        InputConstants.Key key = ModKeyBindings.CYCLE_SPELL.getKey();
        if (minecraft != null && key.getType() == InputConstants.Type.KEYSYM
                && !InputConstants.isKeyDown(minecraft.getWindow().getWindow(), key.getValue())) {
            confirm();
        }
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (ModKeyBindings.CYCLE_SPELL.matches(keyCode, scanCode)) {
            confirm();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        confirm();
        return true;
    }

    private void confirm() {
        if (hovered >= 0) {
            ClientInputEvents.select(hovered);
        }
        onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
