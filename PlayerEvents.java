package com.elementalmastery.event;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.ElementalDataProvider;
import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.element.ElementType;
import com.elementalmastery.network.ModNetwork;
import com.elementalmastery.progression.AttributeHelper;
import com.elementalmastery.progression.Progression;
import com.elementalmastery.spell.SpellTickManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementalMastery.MODID)
public final class PlayerEvents {
    private PlayerEvents() {
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(new ResourceLocation(ElementalMastery.MODID, "data"), new ElementalDataProvider());
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        ModCapabilities.get(original).ifPresent(oldData ->
                ModCapabilities.get(event.getEntity()).ifPresent(newData ->
                        newData.deserializeNBT(oldData.serializeNBT())));
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        refresh(event.getEntity());
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        refresh(event.getEntity());
        // Regresso do End não é morte: nesse caso não se cura o jogador.
        if (!event.isEndConquered() && event.getEntity() instanceof ServerPlayer player) {
            player.setHealth(player.getMaxHealth());
        }
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        refresh(event.getEntity());
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellTickManager.clear(player);
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        SpellTickManager.clearAll();
    }

    private static void refresh(Player entity) {
        if (entity instanceof ServerPlayer player) {
            ModCapabilities.get(player).ifPresent(data -> {
                AttributeHelper.apply(player, data);
                ModNetwork.sync(player);
            });
        }
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive()) {
            return;
        }
        ModCapabilities.get(player).ifPresent(data -> {
            if (data.getElement() == ElementType.NONE) {
                return;
            }
            data.tickCooldowns();
            if (player.tickCount % 20 == 0 && data.getMana() < data.getMaxMana()) {
                data.setMana(data.getMana() + data.getManaRegen());
                ModNetwork.sync(player);
            }
        });
    }

    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            SpellTickManager.tick();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void kill(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer dead) {
            SpellTickManager.clear(dead);
        }
        if (event.getEntity() instanceof Monster
                && event.getSource().getEntity() instanceof ServerPlayer player) {
            ModCapabilities.get(player).ifPresent(data -> Progression.addKill(player, data));
        }
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpellTickManager.reflectThorns(player, event.getSource());
        }
    }
}
