package com.elementalmastery.client;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.IElementalData;
import com.elementalmastery.client.screen.ElementalStatusScreen;
import com.elementalmastery.client.screen.SpellRadialScreen;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.CastSpellPacket;
import com.elementalmastery.network.ModNetwork;
import com.elementalmastery.network.SelectSlotPacket;
import com.elementalmastery.spell.Spell;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementalMastery.MODID, value = Dist.CLIENT)
public final class ClientInputEvents {
    private static final int HOLD_TICKS = 6;
    private static int heldTicks = 0;

    private ClientInputEvents() {
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientElementalData.reset();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused()) {
            return;
        }
        IElementalData data = ClientElementalData.get();
        data.tickCooldowns();

        while (ModKeyBindings.OPEN_MENU.consumeClick()) {
            if (data.getElement() == ElementType.NONE) {
                warnNoElement(mc);
            } else if (mc.screen == null) {
                mc.setScreen(new ElementalStatusScreen());
            }
        }
        while (ModKeyBindings.CAST_SPELL.consumeClick()) {
            if (data.getElement() == ElementType.NONE) {
                warnNoElement(mc);
            } else {
                ModNetwork.CHANNEL.sendToServer(new CastSpellPacket(data.getSelectedSlot()));
            }
        }
        handleCycleKey(mc, data);
    }

    /** Toque curto: próximo slot. Segurar: seletor radial. */
    private static void handleCycleKey(Minecraft mc, IElementalData data) {
        boolean clicked = false;
        while (ModKeyBindings.CYCLE_SPELL.consumeClick()) {
            clicked = true;
        }
        if (mc.screen != null || data.getElement() == ElementType.NONE) {
            heldTicks = 0;
            return;
        }
        if (ModKeyBindings.CYCLE_SPELL.isDown()) {
            if (++heldTicks >= HOLD_TICKS) {
                heldTicks = 0;
                mc.setScreen(new SpellRadialScreen());
            }
        } else {
            if (heldTicks > 0 || clicked) {
                select((data.getSelectedSlot() + 1) % IElementalData.SLOT_COUNT);
            }
            heldTicks = 0;
        }
    }

    public static void select(int slot) {
        IElementalData data = ClientElementalData.get();
        data.setSelectedSlot(slot);
        ModNetwork.CHANNEL.sendToServer(new SelectSlotPacket(slot));
        Minecraft mc = Minecraft.getInstance();
        Spell spell = data.getSlot(slot);
        if (mc.player != null && spell != null) {
            mc.player.displayClientMessage(spell.displayName(), true);
        }
    }

    private static void warnNoElement(Minecraft mc) {
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.translatable("message.elementalmastery.no_element")
                    .withStyle(ChatFormatting.RED), true);
        }
    }
}
