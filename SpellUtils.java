package com.elementalmastery.spell;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public final class SpellUtils {
    private SpellUtils() {
    }

    /** Monstros, mobs que atacam o conjurador e jogadores (só com PvP ativo). */
    public static boolean isEnemy(ServerPlayer caster, LivingEntity target) {
        if (target == caster || !target.isAlive() || target.isSpectator() || caster.isAlliedTo(target)) {
            return false;
        }
        if (target instanceof Player player) {
            return !player.isCreative() && caster.server.isPvpAllowed() && caster.canHarmPlayer(player);
        }
        return target instanceof Enemy || (target instanceof Mob mob && mob.getTarget() == caster);
    }

    public static List<LivingEntity> enemiesAround(ServerPlayer caster, Vec3 center, double radius) {
        AABB box = new AABB(center, center).inflate(radius);
        return caster.serverLevel().getEntitiesOfClass(LivingEntity.class, box,
                entity -> isEnemy(caster, entity)
                        && entity.getBoundingBox().getCenter().distanceToSqr(center) <= radius * radius);
    }

    public static void damage(ServerPlayer caster, LivingEntity target, float amount) {
        target.hurt(caster.damageSources().indirectMagic(caster, caster), amount);
    }

    /** Primeiro inimigo cruzado pelo segmento, ou null. */
    public static LivingEntity firstEnemyOnPath(ServerPlayer caster, Vec3 start, Vec3 end) {
        LivingEntity closest = null;
        double best = Double.MAX_VALUE;
        AABB area = new AABB(start, end).inflate(1.0D);
        for (LivingEntity entity : caster.serverLevel().getEntitiesOfClass(LivingEntity.class, area,
                e -> isEnemy(caster, e))) {
            AABB box = entity.getBoundingBox().inflate(0.35D);
            Optional<Vec3> hit = box.clip(start, end);
            if (hit.isPresent() || box.contains(start)) {
                double distance = start.distanceToSqr(hit.orElse(start));
                if (distance < best) {
                    best = distance;
                    closest = entity;
                }
            }
        }
        return closest;
    }

    public static HitResult blockHit(ServerPlayer caster, Vec3 start, Vec3 end) {
        return caster.serverLevel().clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
    }

    /** Ponto para onde o jogador olha: inimigo, bloco ou o limite do alcance. */
    public static Vec3 aim(ServerPlayer caster, double range) {
        Vec3 start = caster.getEyePosition();
        Vec3 end = blockHit(caster, start, start.add(caster.getLookAngle().scale(range))).getLocation();
        LivingEntity entity = firstEnemyOnPath(caster, start, end);
        return entity != null ? entity.position() : end;
    }

    public static LivingEntity target(ServerPlayer caster, double range) {
        Vec3 start = caster.getEyePosition();
        Vec3 end = blockHit(caster, start, start.add(caster.getLookAngle().scale(range))).getLocation();
        return firstEnemyOnPath(caster, start, end);
    }

    public static void particles(ServerLevel level, ParticleOptions type, Vec3 pos, int count,
                                 double spread, double speed) {
        level.sendParticles(type, pos.x, pos.y, pos.z, count, spread, spread, spread, speed);
    }

    public static void ring(ServerLevel level, ParticleOptions type, Vec3 center, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0D * i / points;
            particles(level, type, center.add(Math.cos(angle) * radius, 0.15D, Math.sin(angle) * radius),
                    1, 0.0D, 0.0D);
        }
    }

    public static void sound(ServerLevel level, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** Relâmpago apenas visual: não incendeia nem causa dano por si. */
    public static void lightningVisual(ServerLevel level, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }
}
