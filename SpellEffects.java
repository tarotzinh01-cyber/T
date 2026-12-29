package com.elementalmastery.spell;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import static com.elementalmastery.spell.SpellUtils.*;

public final class SpellEffects {
    private SpellEffects() {
    }

    /** Devolve false quando a magia não pôde ser lançada (não gasta mana). */
    public static boolean execute(ServerPlayer caster, Spell spell, float power) {
        return switch (spell) {
            case ICE_LANCE -> iceLance(caster, power);
            case FROZEN_PRISON -> frozenPrison(caster, power);
            case BLIZZARD -> blizzard(caster, power);
            case FIREBALL -> fireball(caster, power);
            case FLAME_BURST -> flameBurst(caster, power);
            case FIRE_AURA -> fireAura(caster, power);
            case LIGHTNING_STRIKE -> lightningStrike(caster, power);
            case ELECTRIC_DASH -> electricDash(caster, power);
            case THUNDERSTORM -> thunderstorm(caster, power);
            case QUICK_HEAL -> quickHeal(caster, power);
            case VINE_PRISON -> vinePrison(caster, power);
            case THORNS -> thorns(caster, power);
            case SHORT_TELEPORT -> shortTeleport(caster);
            case VOID_BLAST -> voidBlast(caster, power);
            case BLACK_HOLE -> blackHole(caster, power);
        };
    }

    // ---------- Projéteis ----------

    private static void projectile(ServerPlayer caster, double speed, int life, ParticleOptions trail,
                                   Consumer<Vec3> onImpact) {
        Vec3 velocity = caster.getLookAngle().scale(speed);
        Vec3[] position = {caster.getEyePosition().subtract(0.0D, 0.15D, 0.0D)};
        SpellTickManager.schedule(caster, life, age -> {
            Vec3 start = position[0];
            Vec3 end = start.add(velocity);
            HitResult block = blockHit(caster, start, end);
            if (block.getType() != HitResult.Type.MISS) {
                end = block.getLocation();
            }
            LivingEntity entity = firstEnemyOnPath(caster, start, end);
            for (int i = 1; i <= 4; i++) {
                particles(caster.serverLevel(), trail, start.lerp(end, i / 4.0D), 3, 0.06D, 0.005D);
            }
            if (entity != null) {
                onImpact.accept(entity.getBoundingBox().getCenter());
                return false;
            }
            if (block.getType() != HitResult.Type.MISS || age >= life) {
                onImpact.accept(end);
                return false;
            }
            position[0] = end;
            return true;
        });
    }

    // ---------- Gelo ----------

    private static void chill(LivingEntity target, int ticks, int amplifier) {
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, amplifier));
        target.setTicksFrozen(target.getTicksRequiredToFreeze() + ticks);
    }

    private static boolean iceLance(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        sound(level, caster.position(), SoundEvents.GLASS_BREAK, 0.8F, 1.6F);
        projectile(caster, 1.8D, 25, ParticleTypes.SNOWFLAKE, pos -> {
            particles(level, ParticleTypes.ITEM_SNOWBALL, pos, 30, 0.3D, 0.1D);
            sound(level, pos, SoundEvents.GLASS_BREAK, 1.0F, 1.2F);
            for (LivingEntity target : enemiesAround(caster, pos, 1.5D)) {
                damage(caster, target, 7.0F * power);
                chill(target, 100, 2);
            }
        });
        return true;
    }

    private static void root(ServerPlayer caster, List<LivingEntity> targets, int duration,
                             ParticleOptions particle) {
        SpellTickManager.schedule(caster, duration, age -> {
            for (LivingEntity target : targets) {
                if (!target.isAlive()) {
                    continue;
                }
                target.setDeltaMovement(0.0D, Math.min(0.0D, target.getDeltaMovement().y), 0.0D);
                target.hurtMarked = true;
                if (target instanceof Mob mob) {
                    mob.getNavigation().stop();
                }
                if (age % 4 == 0) {
                    ring(caster.serverLevel(), particle, target.position(), target.getBbWidth() * 0.8D, 10);
                    ring(caster.serverLevel(), particle,
                            target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D),
                            target.getBbWidth() * 0.8D, 10);
                }
            }
            return true;
        });
    }

    private static boolean noTarget(ServerPlayer caster) {
        caster.displayClientMessage(Component.translatable("message.elementalmastery.no_target"), true);
        return false;
    }

    private static boolean frozenPrison(ServerPlayer caster, float power) {
        LivingEntity aimed = target(caster, 20.0D);
        if (aimed == null) {
            return noTarget(caster);
        }
        List<LivingEntity> targets = enemiesAround(caster, aimed.getBoundingBox().getCenter(), 2.5D);
        for (LivingEntity target : targets) {
            damage(caster, target, 4.0F * power);
            chill(target, 100, 6);
        }
        root(caster, targets, 100, ParticleTypes.SNOWFLAKE);
        sound(caster.serverLevel(), aimed.position(), SoundEvents.PLAYER_HURT_FREEZE, 1.2F, 0.7F);
        return true;
    }

    private static boolean blizzard(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        sound(level, caster.position(), SoundEvents.POWDER_SNOW_PLACE, 1.5F, 0.6F);
        SpellTickManager.schedule(caster, 160, age -> {
            Vec3 center = caster.position();
            particles(level, ParticleTypes.SNOWFLAKE, center.add(0.0D, 2.0D, 0.0D), 40, 3.0D, 0.08D);
            if (age % 20 == 1) {
                sound(level, center, SoundEvents.POWDER_SNOW_PLACE, 1.0F, 0.5F);
                for (LivingEntity target : enemiesAround(caster, center, 6.0D)) {
                    damage(caster, target, 2.5F * power);
                    chill(target, 60, 2);
                }
            }
            return true;
        });
        return true;
    }

    // ---------- Fogo ----------

    private static boolean fireball(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        sound(level, caster.position(), SoundEvents.BLAZE_SHOOT, 1.0F, 0.9F);
        projectile(caster, 1.3D, 35, ParticleTypes.FLAME, pos -> {
            particles(level, ParticleTypes.EXPLOSION, pos, 2, 0.4D, 0.0D);
            particles(level, ParticleTypes.LAVA, pos, 15, 0.4D, 0.1D);
            sound(level, pos, SoundEvents.GENERIC_EXPLODE, 0.8F, 1.3F);
            for (LivingEntity target : enemiesAround(caster, pos, 2.5D)) {
                damage(caster, target, 8.0F * power);
                target.setSecondsOnFire(4);
            }
        });
        return true;
    }

    private static boolean flameBurst(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        Vec3 center = caster.position();
        for (double radius = 1.0D; radius <= 5.0D; radius += 1.0D) {
            ring(level, ParticleTypes.FLAME, center, radius, (int) (radius * 16));
        }
        sound(level, center, SoundEvents.FIRECHARGE_USE, 1.4F, 0.7F);
        for (LivingEntity target : enemiesAround(caster, center, 5.5D)) {
            damage(caster, target, 9.0F * power);
            target.setSecondsOnFire(5);
            target.knockback(1.0D, center.x - target.getX(), center.z - target.getZ());
            target.hurtMarked = true;
        }
        return true;
    }

    private static boolean fireAura(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        caster.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));
        sound(level, caster.position(), SoundEvents.FIRECHARGE_USE, 1.2F, 1.0F);
        SpellTickManager.schedule(caster, 200, age -> {
            Vec3 center = caster.position();
            if (age % 3 == 0) {
                ring(level, ParticleTypes.FLAME, center, 2.0D, 14);
            }
            if (age % 20 == 1) {
                for (LivingEntity target : enemiesAround(caster, center, 3.5D)) {
                    damage(caster, target, 3.0F * power);
                    target.setSecondsOnFire(3);
                }
            }
            return true;
        });
        return true;
    }

    // ---------- Raio ----------

    private static void strike(ServerPlayer caster, Vec3 pos, float amount) {
        ServerLevel level = caster.serverLevel();
        lightningVisual(level, pos);
        particles(level, ParticleTypes.ELECTRIC_SPARK, pos.add(0.0D, 1.0D, 0.0D), 30, 0.6D, 0.2D);
        for (LivingEntity target : enemiesAround(caster, pos.add(0.0D, 1.0D, 0.0D), 3.0D)) {
            damage(caster, target, amount);
        }
    }

    private static boolean lightningStrike(ServerPlayer caster, float power) {
        strike(caster, aim(caster, 30.0D), 10.0F * power);
        return true;
    }

    private static boolean electricDash(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        Vec3 look = caster.getLookAngle();
        caster.stopRiding();
        caster.setDeltaMovement(look.x * 2.2D, Math.max(-0.4D, Math.min(0.8D, look.y * 1.4D + 0.15D)),
                look.z * 2.2D);
        caster.hurtMarked = true;
        sound(level, caster.position(), SoundEvents.TRIDENT_RIPTIDE_3, 1.0F, 1.4F);
        Set<UUID> hit = new HashSet<>();
        SpellTickManager.schedule(caster, 10, age -> {
            Vec3 center = caster.getBoundingBox().getCenter();
            particles(level, ParticleTypes.ELECTRIC_SPARK, center, 20, 0.4D, 0.2D);
            caster.resetFallDistance();
            for (LivingEntity target : enemiesAround(caster, center, 2.0D)) {
                if (hit.add(target.getUUID())) {
                    damage(caster, target, 7.0F * power);
                }
            }
            return true;
        });
        return true;
    }

    private static boolean thunderstorm(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        Vec3 center = aim(caster, 25.0D);
        sound(level, center, SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0F, 0.8F);
        SpellTickManager.schedule(caster, 120, age -> {
            if (age % 4 == 0) {
                particles(level, ParticleTypes.LARGE_SMOKE, center.add(0.0D, 6.0D, 0.0D), 15, 3.0D, 0.01D);
            }
            if (age % 12 == 0) {
                List<LivingEntity> targets = enemiesAround(caster, center, 8.0D);
                Vec3 pos = targets.isEmpty()
                        ? center.add((level.random.nextDouble() - 0.5D) * 10.0D, 0.0D,
                                (level.random.nextDouble() - 0.5D) * 10.0D)
                        : targets.get(level.random.nextInt(targets.size())).position();
                strike(caster, pos, 6.0F * power);
            }
            return true;
        });
        return true;
    }

    // ---------- Natureza ----------

    private static boolean quickHeal(ServerPlayer caster, float power) {
        if (caster.getHealth() >= caster.getMaxHealth()) {
            caster.displayClientMessage(Component.translatable("message.elementalmastery.full_health"), true);
            return false;
        }
        ServerLevel level = caster.serverLevel();
        caster.heal(8.0F * power);
        particles(level, ParticleTypes.HAPPY_VILLAGER, caster.position().add(0.0D, 1.0D, 0.0D), 30, 0.6D, 0.0D);
        particles(level, ParticleTypes.HEART, caster.position().add(0.0D, 2.0D, 0.0D), 5, 0.4D, 0.0D);
        sound(level, caster.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 1.2F);
        return true;
    }

    private static boolean vinePrison(ServerPlayer caster, float power) {
        LivingEntity aimed = target(caster, 20.0D);
        if (aimed == null) {
            return noTarget(caster);
        }
        List<LivingEntity> targets = enemiesAround(caster, aimed.getBoundingBox().getCenter(), 3.5D);
        for (LivingEntity target : targets) {
            damage(caster, target, 4.0F * power);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 6));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
        }
        root(caster, targets, 100,
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState()));
        sound(caster.serverLevel(), aimed.position(), SoundEvents.GRASS_BREAK, 2.0F, 0.6F);
        return true;
    }

    private static boolean thorns(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        Vec3 center = caster.position();
        SpellTickManager.addThorns(caster, 240, 5.0F * power);
        for (LivingEntity target : enemiesAround(caster, center, 4.0D)) {
            damage(caster, target, 7.0F * power);
        }
        ring(level, ParticleTypes.COMPOSTER, center, 4.0D, 60);
        sound(level, center, SoundEvents.SWEET_BERRY_BUSH_BREAK, 2.0F, 0.7F);
        SpellTickManager.schedule(caster, 240, age -> {
            if (age % 5 == 0) {
                ring(level, ParticleTypes.COMPOSTER, caster.position().add(0.0D, 0.8D, 0.0D), 0.8D, 6);
            }
            return true;
        });
        return true;
    }

    // ---------- Void ----------

    private static boolean shortTeleport(ServerPlayer caster) {
        ServerLevel level = caster.serverLevel();
        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        Vec3 start = caster.position();
        double reach = blockHit(caster, eye, eye.add(look.scale(12.0D))).getLocation().distanceTo(eye);
        AABB box = caster.getBoundingBox();
        for (double distance = reach; distance >= 1.0D; distance -= 0.5D) {
            Vec3 destination = start.add(look.scale(distance));
            BlockPos pos = BlockPos.containing(destination);
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.noCollision(caster, box.move(destination.subtract(start)))) {
                continue;
            }
            particles(level, ParticleTypes.PORTAL, start.add(0.0D, 1.0D, 0.0D), 40, 0.3D, 0.5D);
            caster.stopRiding();
            caster.teleportTo(destination.x, destination.y, destination.z);
            caster.resetFallDistance();
            particles(level, ParticleTypes.REVERSE_PORTAL, destination.add(0.0D, 1.0D, 0.0D), 40, 0.3D, 0.1D);
            sound(level, destination, SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
            return true;
        }
        caster.displayClientMessage(Component.translatable("message.elementalmastery.no_space"), true);
        return false;
    }

    private static boolean voidBlast(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        for (int i = 1; i <= 10; i++) {
            particles(level, ParticleTypes.DRAGON_BREATH, eye.add(look.scale(i)), 8, i * 0.1D, 0.02D);
        }
        sound(level, eye, SoundEvents.WARDEN_SONIC_BOOM, 0.7F, 1.4F);
        for (LivingEntity target : enemiesAround(caster, eye, 10.0D)) {
            Vec3 direction = target.getBoundingBox().getCenter().subtract(eye).normalize();
            if (direction.dot(look) > 0.8D && caster.hasLineOfSight(target)) {
                damage(caster, target, 11.0F * power);
                target.knockback(1.4D, -look.x, -look.z);
                target.hurtMarked = true;
            }
        }
        return true;
    }

    private static boolean blackHole(ServerPlayer caster, float power) {
        ServerLevel level = caster.serverLevel();
        Vec3 eye = caster.getEyePosition();
        Vec3 hit = blockHit(caster, eye, eye.add(caster.getLookAngle().scale(18.0D))).getLocation();
        Vec3 center = hit.subtract(caster.getLookAngle().scale(0.5D)).add(0.0D, 1.0D, 0.0D);
        sound(level, center, SoundEvents.BEACON_ACTIVATE, 2.0F, 0.5F);
        SpellTickManager.schedule(caster, 100, age -> {
            particles(level, ParticleTypes.SQUID_INK, center, 12, 0.2D, 0.02D);
            particles(level, ParticleTypes.REVERSE_PORTAL, center, 30, 0.3D, 0.8D);
            for (LivingEntity target : enemiesAround(caster, center, 9.0D)) {
                Vec3 offset = center.subtract(target.getBoundingBox().getCenter());
                if (offset.lengthSqr() > 0.25D) {
                    Vec3 pull = offset.normalize().scale(0.14D);
                    target.setDeltaMovement(target.getDeltaMovement().scale(0.85D).add(pull));
                    target.hurtMarked = true;
                }
                if (age % 20 == 0 && offset.lengthSqr() <= 9.0D) {
                    damage(caster, target, 3.0F * power);
                }
            }
            if (age == 100) {
                particles(level, ParticleTypes.EXPLOSION, center, 6, 1.0D, 0.0D);
                sound(level, center, SoundEvents.GENERIC_EXPLODE, 1.2F, 0.6F);
                for (LivingEntity target : enemiesAround(caster, center, 3.5D)) {
                    damage(caster, target, 10.0F * power);
                }
            }
            return true;
        });
        return true;
    }
}
