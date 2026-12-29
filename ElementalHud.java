package com.elementalmastery.client;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.IElementalData;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.spell.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementalMastery.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ElementalHud {
    private ElementalHud() {
    }

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("elemental_hud", ElementalHud::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        IElementalData data = ClientElementalData.get();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()
                || data.getElement() == ElementType.NONE) {
            return;
        }
        int x = width - 98;
        int y = height - 42;

        drawManaBar(graphics, gui.getFont(), data, x, y, 92);
        for (int slot = 0; slot < IElementalData.SLOT_COUNT; slot++) {
            drawSlot(graphics, gui.getFont(), data, slot, x + slot * 23, y + 14,
                    slot == data.getSelectedSlot());
        }
    }

    public static void drawManaBar(GuiGraphics graphics, Font font, IElementalData data, int x, int y, int width) {
        graphics.fill(x, y, x + width, y + 11, 0xFF0B1020);
        int filled = (int) ((width - 2) * Math.min(1.0F, data.getMana() / data.getMaxMana()));
        graphics.fillGradient(x + 1, y + 1, x + 1 + filled, y + 10, 0xFF4FA8FF, 0xFF1F4FBF);
        String text = (int) data.getMana() + " / " + data.getMaxMana();
        graphics.drawCenteredString(font, text, x + width / 2, y + 2, 0xFFFFFF);
    }

    /** Slot 22x22 com ícone, sombra de recarga e segundos restantes. */
    public static void drawSlot(GuiGraphics graphics, Font font, IElementalData data, int slot,
                                int x, int y, boolean selected) {
        Spell spell = data.getSlot(slot);
        int border = selected ? 0xFF000000 | data.getElement().color() : 0xFF3A3F55;
        graphics.fill(x, y, x + 22, y + 22, border);
        graphics.fill(x + (selected ? 2 : 1), y + (selected ? 2 : 1),
                x + 22 - (selected ? 2 : 1), y + 22 - (selected ? 2 : 1), 0xE0101420);
        if (spell == null) {
            graphics.drawCenteredString(font, String.valueOf(slot + 1), x + 11, y + 7, 0x666666);
            return;
        }
        SpellIcons.draw(graphics, spell, x + 3, y + 3, 2, data.getMana() < spell.manaCost());
        int cooldown = data.getCooldown(spell);
        if (cooldown > 0) {
            int shade = (int) Math.ceil(20.0D * cooldown / spell.cooldown());
            graphics.fill(x + 1, y + 21 - shade, x + 21, y + 21, 0xB0000000);
            graphics.drawCenteredString(font, String.valueOf((cooldown + 19) / 20), x + 11, y + 7, 0xFFFFFF);
        }
    }
}
