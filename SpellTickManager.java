package com.elementalmastery.spell;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntPredicate;

/** Efeitos com duração (projéteis, auras, tempestades...), executados no servidor. */
public final class SpellTickManager {
    private static final List<Task> TASKS = new ArrayList<>();
    private static final Map<UUID, Thorns> THORNS = new HashMap<>();

    private SpellTickManager() {
    }

    private static final class Task {
        private final ServerPlayer owner;
        private final ServerLevel level;
        private final int duration;
        private final IntPredicate action;
        private int age;

        private Task(ServerPlayer owner, int duration, IntPredicate action) {
            this.owner = owner;
            this.level = owner.serverLevel();
            this.duration = duration;
            this.action = action;
        }

        private boolean run() {
            if (!owner.isAlive() || owner.isRemoved() || owner.hasDisconnected() || owner.serverLevel() != level) {
                return false;
            }
            age++;
            return action.test(age) && age < duration;
        }
    }

    private record Thorns(int expiresAt, float damage) {
    }

    /** A ação recebe a idade em ticks e devolve false para terminar mais cedo. */
    public static void schedule(ServerPlayer owner, int duration, IntPredicate action) {
        TASKS.add(new Task(owner, duration, action));
    }

    public static void addThorns(ServerPlayer player, int duration, float damage) {
        THORNS.put(player.getUUID(), new Thorns(player.server.getTickCount() + duration, damage));
    }

    public static void reflectThorns(ServerPlayer victim, DamageSource source) {
        Thorns thorns = THORNS.get(victim.getUUID());
        if (thorns == null || source.is(DamageTypes.THORNS)) {
            return;
        }
        if (victim.server.getTickCount() > thorns.expiresAt()) {
            THORNS.remove(victim.getUUID());
            return;
        }
        if (source.getEntity() instanceof LivingEntity attacker && attacker != victim) {
            attacker.hurt(victim.damageSources().thorns(victim), thorns.damage());
        }
    }

    public static void tick() {
        for (Task task : new ArrayList<>(TASKS)) {
            if (!task.run()) {
                TASKS.remove(task);
            }
        }
    }

    public static void clear(ServerPlayer player) {
        TASKS.removeIf(task -> task.owner.getUUID().equals(player.getUUID()));
        THORNS.remove(player.getUUID());
    }

    public static void clearAll() {
        TASKS.clear();
        THORNS.clear();
    }
}
