package com.elementalmastery.client.screen;

import com.elementalmastery.capability.IElementalData;
import com.elementalmastery.capability.StatType;
import com.elementalmastery.client.ClientElementalData;
import com.elementalmastery.client.ElementalHud;
import com.elementalmastery.client.ModKeyBindings;
import com.elementalmastery.client.SpellIcons;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.AllocateStatPacket;
import com.elementalmastery.network.EquipSpellPacket;
import com.elementalmastery.network.ModNetwork;
import com.elementalmastery.network.SelectSlotPacket;
import com.elementalmastery.network.UnlockSpellPacket;
import com.elementalmastery.progression.Progression;
import com.elementalmastery.spell.Spell;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ElementalStatusScreen extends Screen {
    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 232;
    private static final int LEFT_WIDTH = 176;
    private static final int NODE_SIZE = 28;

    private final Button[] plusButtons = new Button[StatType.values().length];
    private int left;
    private int top;

    public ElementalStatusScreen() {
        super(Component.translatable("screen.elementalmastery.status"));
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        for (StatType stat : StatType.values()) {
            int index = stat.ordinal();
            plusButtons[index] = addRenderableWidget(Button.builder(Component.literal("+"),
                            button -> ModNetwork.CHANNEL.sendToServer(new AllocateStatPacket(index)))
                    .bounds(left + LEFT_WIDTH - 24, rowY(index), 16, 16)
                    .build());
        }
        updateButtons();
    }

    private int rowY(int index) {
        return top + 134 + index * 23;
    }

    private void updateButtons() {
        IElementalData data = ClientElementalData.get();
        for (StatType stat : StatType.values()) {
            plusButtons[stat.ordinal()].active =
                    data.getStatPoints() > 0 && data.getStat(stat) < StatType.MAX_POINTS;
        }
    }

    @Override
    public void tick() {
        if (ClientElementalData.get().getElement() == ElementType.NONE) {
            onClose();
            return;
        }
        updateButtons();
    }

    private int nodeX() {
        return left + LEFT_WIDTH + 18;
    }

    private int nodeY(Spell spell) {
        return top + 30 + (spell.tier() - 1) * 46;
    }

    private int slotX(int slot) {
        return left + LEFT_WIDTH + 50 + slot * 34;
    }

    private int slotY() {
        return top + 186;
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int size) {
        return mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size;
    }

    private void panel(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x, y, x + w, y + h, 0xE8080C18);
        graphics.renderOutline(x, y, w, h, color);
        graphics.renderOutline(x + 2, y + 2, w - 4, h - 4, 0x55000000 | (color & 0xFFFFFF));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        IElementalData data = ClientElementalData.get();
        int accent = 0xFF000000 | data.getElement().color();

        panel(graphics, left, top, LEFT_WIDTH, PANEL_HEIGHT, accent);
        panel(graphics, left + LEFT_WIDTH + 4, top, PANEL_WIDTH - LEFT_WIDTH - 4, PANEL_HEIGHT, accent);
        renderStatus(graphics, data, mouseX, mouseY);
        renderTree(graphics, data, accent);
        renderSlots(graphics, data);

        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltips(graphics, data, mouseX, mouseY);
    }

    private void renderStatus(GuiGraphics graphics, IElementalData data, int mouseX, int mouseY) {
        graphics.drawCenteredString(font, Component.translatable("screen.elementalmastery.status"),
                left + LEFT_WIDTH / 2, top + 7, 0x8FE9FF);

        graphics.fill(left + 8, top + 20, left + 66, top + 108, 0xFF101828);
        if (minecraft != null && minecraft.player != null) {
            int modelX = left + 37;
            int modelY = top + 100;
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, modelX, modelY, 34,
                    modelX - mouseX, modelY - 50 - mouseY, minecraft.player);
        }

        int x = left + 73;
        graphics.drawString(font, data.getElement().displayName(), x, top + 22, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("screen.elementalmastery.level", data.getLevel()),
                x, top + 35, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("screen.elementalmastery.kills", data.getKills()),
                x, top + 48, 0xFFFFFF);
        Component next = data.getLevel() >= Progression.MAX_LEVEL
                ? Component.translatable("screen.elementalmastery.max_level")
                : Component.translatable("screen.elementalmastery.next",
                        Progression.killsForLevel(data.getLevel() + 1) - data.getKills());
        graphics.drawString(font, next, x, top + 61, 0x999999);
        graphics.drawString(font, Component.translatable("screen.elementalmastery.stat_points",
                data.getStatPoints()), x, top + 78, 0xFFD75E);
        graphics.drawString(font, Component.translatable("screen.elementalmastery.skill_points",
                data.getSkillPoints()), x, top + 91, 0xFFD75E);

        ElementalHud.drawManaBar(graphics, font, data, left + 8, top + 115, LEFT_WIDTH - 16);

        for (StatType stat : StatType.values()) {
            int y = rowY(stat.ordinal()) + 4;
            graphics.drawString(font, stat.displayName(), left + 10, y, 0xE0E0E0);
            graphics.drawString(font, String.valueOf(data.getStat(stat)), left + LEFT_WIDTH - 42, y, 0x8FE9FF);
        }
    }

    private void renderTree(GuiGraphics graphics, IElementalData data, int accent) {
        graphics.drawCenteredString(font, Component.translatable("screen.elementalmastery.tree"),
                left + LEFT_WIDTH + (PANEL_WIDTH - LEFT_WIDTH) / 2 + 2, top + 9, 0x8FE9FF);

        for (Spell spell : Spell.of(data.getElement())) {
            int x = nodeX();
            int y = nodeY(spell);
            boolean unlocked = data.isUnlocked(spell);
            if (spell.previous() != null) {
                graphics.fill(x + NODE_SIZE / 2 - 1, y - 18, x + NODE_SIZE / 2 + 1, y,
                        unlocked ? accent : 0xFF444A60);
            }
            int border = unlocked ? accent : data.canUnlock(spell) ? 0xFFFFD75E : 0xFF444A60;
            graphics.fill(x, y, x + NODE_SIZE, y + NODE_SIZE, border);
            graphics.fill(x + 2, y + 2, x + NODE_SIZE - 2, y + NODE_SIZE - 2, 0xFF101420);
            SpellIcons.draw(graphics, spell, x + 6, y + 6, 2, !unlocked);

            graphics.drawString(font, spell.displayName(), x + NODE_SIZE + 8, y + 4,
                    unlocked ? 0xFFFFFF : 0x999999);
            Component state = unlocked
                    ? Component.translatable("screen.elementalmastery.unlocked")
                    : Component.translatable("screen.elementalmastery.requires", spell.requiredKills());
            graphics.drawString(font, state, x + NODE_SIZE + 8, y + 16,
                    unlocked ? 0x6FE06F : data.canUnlock(spell) ? 0xFFD75E : 0x777777);
        }
    }

    private void renderSlots(GuiGraphics graphics, IElementalData data) {
        graphics.drawCenteredString(font, Component.translatable("screen.elementalmastery.slots"),
                slotX(0) + 62, slotY() - 12, 0xBBBBBB);
        for (int slot = 0; slot < IElementalData.SLOT_COUNT; slot++) {
            ElementalHud.drawSlot(graphics, font, data, slot, slotX(slot), slotY(),
                    slot == data.getSelectedSlot());
        }
        graphics.drawCenteredString(font, Component.translatable("screen.elementalmastery.hint"),
                slotX(0) + 62, slotY() + 28, 0x777777);
    }

    private void renderTooltips(GuiGraphics graphics, IElementalData data, int mouseX, int mouseY) {
        for (Spell spell : Spell.of(data.getElement())) {
            if (inside(mouseX, mouseY, nodeX(), nodeY(spell), NODE_SIZE)) {
                List<Component> lines = new ArrayList<>();
                lines.add(spell.displayName().withStyle(style -> style.withColor(spell.element().color())));
                lines.add(spell.description().withStyle(ChatFormatting.GRAY));
                lines.add(Component.translatable("screen.elementalmastery.cost",
                        spell.manaCost(), spell.cooldown() / 20).withStyle(ChatFormatting.BLUE));
                if (!data.isUnlocked(spell)) {
                    lines.add(Component.translatable("screen.elementalmastery.requires", spell.requiredKills())
                            .withStyle(data.getKills() >= spell.requiredKills()
                                    ? ChatFormatting.GREEN : ChatFormatting.RED));
                    if (spell.previous() != null) {
                        lines.add(Component.translatable("screen.elementalmastery.requires_previous",
                                spell.previous().displayName()).withStyle(data.isUnlocked(spell.previous())
                                ? ChatFormatting.GREEN : ChatFormatting.RED));
                    }
                    lines.add(Component.translatable("screen.elementalmastery.costs_point")
                            .withStyle(data.getSkillPoints() > 0 ? ChatFormatting.GREEN : ChatFormatting.RED));
                }
                graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
            }
        }
        for (StatType stat : StatType.values()) {
            if (inside(mouseX, mouseY, left + 10, rowY(stat.ordinal()), 16)) {
                graphics.renderTooltip(font, Component.translatable("stat.elementalmastery."
                        + stat.name().toLowerCase(java.util.Locale.ROOT) + ".desc"), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        IElementalData data = ClientElementalData.get();
        for (Spell spell : Spell.of(data.getElement())) {
            if (button == 0 && inside(mouseX, mouseY, nodeX(), nodeY(spell), NODE_SIZE)) {
                if (data.isUnlocked(spell)) {
                    ModNetwork.CHANNEL.sendToServer(
                            new EquipSpellPacket(data.getSelectedSlot(), spell.ordinal()));
                } else if (data.canUnlock(spell)) {
                    ModNetwork.CHANNEL.sendToServer(new UnlockSpellPacket(spell.ordinal()));
                }
                return true;
            }
        }
        for (int slot = 0; slot < IElementalData.SLOT_COUNT; slot++) {
            if (inside(mouseX, mouseY, slotX(slot), slotY(), 22)) {
                if (button == 1) {
                    ModNetwork.CHANNEL.sendToServer(new EquipSpellPacket(slot, -1));
                } else {
                    data.setSelectedSlot(slot);
                    ModNetwork.CHANNEL.sendToServer(new SelectSlotPacket(slot));
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeyBindings.OPEN_MENU.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
