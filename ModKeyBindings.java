package com.elementalmastery.client;

import com.elementalmastery.ElementalMastery;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ElementalMastery.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModKeyBindings {
    private static final String CATEGORY = "key.categories.elementalmastery";

    public static final KeyMapping OPEN_MENU = create("open_menu", GLFW.GLFW_KEY_K);
    public static final KeyMapping CYCLE_SPELL = create("cycle_spell", GLFW.GLFW_KEY_R);
    public static final KeyMapping CAST_SPELL = create("cast_spell", GLFW.GLFW_KEY_V);

    private ModKeyBindings() {
    }

    private static KeyMapping create(String name, int key) {
        return new KeyMapping("key.elementalmastery." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, key, CATEGORY);
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU);
        event.register(CYCLE_SPELL);
        event.register(CAST_SPELL);
    }
}
