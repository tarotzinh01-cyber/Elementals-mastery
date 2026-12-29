package com.elementalmastery.power;

import com.elementalmastery.capability.ModCapabilities;
import com.elementalmastery.element.ElementPower;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PowerExecutor {

    // Para cada jogador: o tick do servidor em que cada poder fica novamente disponível
    private static final Map<UUID, Map<ElementPower, Long>> COOLDOWNS = new HashMap<>();

    private PowerExecutor() {
    }

    public static void clearCooldowns(UUID id) {
        COOLDOWNS.remove(id);
    }

    public static void clearAll() {
        COOLDOWNS.clear();
    }

    public static void tryUse(ServerPlayer player, int tier) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        player.getCapability(ModCapabilities.ELEMENTAL_DATA).ifPresent(data -> {
            ElementPower power = ElementPower.of(data.getElement(), tier);
            if (power == null || !data.isUnlocked(power)) {
                player.displayClientMessage(Component.translatable("message.elementalmastery.locked")
                        .withStyle(ChatFormatting.RED), true);
                return;
            }
            long now = player.server.overworld().getGameTime();
            Map<ElementPower, Long> map = COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new HashMap<>());
            long readyAt = map.getOrDefault(power, 0L);
            if (now < readyAt) {
                long seconds = (readyAt - now + 19) / 20;
                player.displayClientMessage(Component.translatable("message.elementalmastery.cooldown", seconds)
                        .withStyle(ChatFormatting.GRAY), true);
                return;
            }
            if (execute(player, power)) {
                map.put(power, now + power.getCooldownTicks());
            } else {
                player.displayClientMessage(Component.translatable("message.elementalmastery.no_target")
                        .withStyle(ChatFormatting.GRAY), true);
            }
        });
    }

    private static boolean execute(ServerPlayer player, ElementPower power) {
        return switch (power) {
            case ICE_1 -> frostBreath(player);
            case ICE_2 -> icePrison(player);
            case ICE_3 -> absoluteZero(player);
            case FIRE_1 -> fireball(player);
            case FIRE_2 -> flameNova(player);
            case FIRE_3 -> meteorRain(player);
            case LIGHTNING_1 -> lightningStrike(player);
            case LIGHTNING_2 -> chainLightning(player);
            case LIGHTNING_3 -> storm(player);
            case NATURE_1 -> regeneration(player);
            case NATURE_2 -> roots(player);
            case NATURE_3 -> forestBlessing(player);
            case VOID_1 -> blink(player);
            case VOID_2 -> voidPulse(player);
            case VOID_3 -> singularity(player);
        };
    }

    // ---------- Gelo ----------

    private static boolean frostBreath(ServerPlayer player) {
        for (LivingEntity target : enemiesAround(player, player.position(), 6)) {
            effect(player, target, MobEffects.MOVEMENT_SLOWDOWN, 100, 1);
            target.setTicksFrozen(200);
        }
        burst(player.serverLevel(), ParticleTypes.SNOWFLAKE, player.position(), 120, 3.0);
        sound(player, SoundEvents.PLAYER_HURT_FREEZE);
        return true;
    }

    private static boolean icePrison(ServerPlayer player) {
        LivingEntity target = lookedEnemy(player, 20);
        if (target == null) {
            return false;
        }
        effect(player, target, MobEffects.MOVEMENT_SLOWDOWN, 120, 6);
        target.setTicksFrozen(300);
        damage(player, target, 6);
        burst(player.serverLevel(), ParticleTypes.SNOWFLAKE, target.position(), 80, 0.6);
        sound(player, SoundEvents.GLASS_BREAK);
        return true;
    }

    private static boolean absoluteZero(ServerPlayer player) {
        for (LivingEntity target : enemiesAround(player, player.position(), 10)) {
            effect(player, target, MobEffects.MOVEMENT_SLOWDOWN, 160, 3);
            effect(player, target, MobEffects.WEAKNESS, 160, 1);
            target.setTicksFrozen(400);
            damage(player, target, 10);
        }
        burst(player.serverLevel(), ParticleTypes.SNOWFLAKE, player.position(), 500, 6.0);
        sound(player, SoundEvents.GLASS_BREAK);
        return true;
    }

    // ---------- Fogo ----------

    private static boolean fireball(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        spawnFireball(player, player.getEyePosition().add(look), look);
        sound(player, SoundEvents.BLAZE_SHOOT);
        return true;
    }

    private static boolean flameNova(ServerPlayer player) {
        for (LivingEntity target : enemiesAround(player, player.position(), 6)) {
            target.setSecondsOnFire(6);
            damage(player, target, 6);
        }
        burst(player.serverLevel(), ParticleTypes.FLAME, player.position(), 200, 3.0);
        sound(player, SoundEvents.FIRECHARGE_USE);
        return true;
    }

    private static boolean meteorRain(ServerPlayer player) {
        Vec3 center = lookedPosition(player, 32);
        for (int i = 0; i < 12; i++) {
            double offsetX = (player.getRandom().nextDouble() - 0.5) * 8;
            double offsetZ = (player.getRandom().nextDouble() - 0.5) * 8;
            double height = 8 + player.getRandom().nextDouble() * 4;
            spawnFireball(player, center.add(offsetX, height, offsetZ), new Vec3(0, -1, 0));
        }
        for (LivingEntity target : enemiesAround(player, center, 6)) {
            target.setSecondsOnFire(8);
            damage(player, target, 10);
        }
        burst(player.serverLevel(), ParticleTypes.LAVA, center, 80, 3.0);
        sound(player, SoundEvents.BLAZE_SHOOT);
        return true;
    }

    private static void spawnFireball(ServerPlayer player, Vec3 pos, Vec3 direction) {
        SmallFireball ball = new SmallFireball(player.level(), player, direction.x, direction.y, direction.z);
        ball.setPos(pos.x, pos.y, pos.z);
        player.level().addFreshEntity(ball);
    }

    // ---------- Raio ----------

    private static boolean lightningStrike(ServerPlayer player) {
        Vec3 pos = lookedPosition(player, 32);
        visualBolt(player.serverLevel(), pos);
        for (LivingEntity target : enemiesAround(player, pos, 3)) {
            damage(player, target, 9);
        }
        return true;
    }

    private static boolean chainLightning(ServerPlayer player) {
        LivingEntity first = lookedEnemy(player, 24);
        if (first == null) {
            return false;
        }
        Vec3 origin = first.position();
        enemiesAround(player, origin, 8).stream()
                .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(origin)))
                .limit(5)
                .forEach(target -> {
                    visualBolt(player.serverLevel(), target.position());
                    damage(player, target, 8);
                    effect(player, target, MobEffects.MOVEMENT_SLOWDOWN, 40, 2);
                });
        return true;
    }

    private static boolean storm(ServerPlayer player) {
        List<LivingEntity> targets = enemiesAround(player, player.position(), 14);
        if (targets.isEmpty()) {
            return false;
        }
        targets.stream().limit(10).forEach(target -> {
            visualBolt(player.serverLevel(), target.position());
            damage(player, target, 16);
        });
        return true;
    }

    private static void visualBolt(ServerLevel level, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos);
            // Só visual: o dano é aplicado à parte para o abate contar para o jogador
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
            burst(level, ParticleTypes.ELECTRIC_SPARK, pos, 40, 1.0);
        }
    }

    // ---------- Natureza ----------

    private static boolean regeneration(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
        burst(player.serverLevel(), ParticleTypes.HAPPY_VILLAGER, player.position(), 40, 0.8);
        sound(player, SoundEvents.BONE_MEAL_USE);
        return true;
    }

    private static boolean roots(ServerPlayer player) {
        for (LivingEntity target : enemiesAround(player, player.position(), 8)) {
            effect(player, target, MobEffects.MOVEMENT_SLOWDOWN, 100, 5);
            effect(player, target, MobEffects.POISON, 120, 1);
            damage(player, target, 3);
        }
        burst(player.serverLevel(), ParticleTypes.COMPOSTER, player.position(), 200, 4.0);
        sound(player, SoundEvents.GRASS_BREAK);
        return true;
    }

    private static boolean forestBlessing(ServerPlayer player) {
        for (ServerPlayer ally : player.serverLevel().players()) {
            boolean isAlly = ally == player || player.isAlliedTo(ally) || !player.server.isPvpAllowed();
            if (isAlly && ally.distanceToSqr(player) <= 100) {
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
                ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 2));
                ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1));
                burst(player.serverLevel(), ParticleTypes.HAPPY_VILLAGER, ally.position(), 60, 1.0);
            }
        }
        sound(player, SoundEvents.BONE_MEAL_USE);
        return true;
    }

    // ---------- Void ----------

    private static boolean blink(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        double maxDistance = Math.min(10, eye.distanceTo(lookedPosition(player, 10)));
        for (double d = maxDistance; d >= 1; d -= 0.5) {
            Vec3 destination = player.position().add(look.scale(d));
            AABB box = player.getBoundingBox().move(destination.subtract(player.position()));
            if (player.level().noCollision(player, box)
                    && player.level().getWorldBorder().isWithinBounds(BlockPos.containing(destination))) {
                burst(player.serverLevel(), ParticleTypes.PORTAL, player.position(), 60, 0.5);
                player.stopRiding();
                player.teleportTo(destination.x, destination.y, destination.z);
                player.resetFallDistance();
                burst(player.serverLevel(), ParticleTypes.PORTAL, destination, 60, 0.5);
                sound(player, SoundEvents.ENDERMAN_TELEPORT);
                return true;
            }
        }
        return false;
    }

    private static boolean voidPulse(ServerPlayer player) {
        for (LivingEntity target : enemiesAround(player, player.position(), 8)) {
            pull(target, player.position(), 0.9);
            damage(player, target, 7);
            effect(player, target, MobEffects.WITHER, 80, 1);
        }
        burst(player.serverLevel(), ParticleTypes.REVERSE_PORTAL, player.position(), 200, 3.0);
        sound(player, SoundEvents.ENDERMAN_TELEPORT);
        return true;
    }

    private static boolean singularity(ServerPlayer player) {
        Vec3 center = lookedPosition(player, 24);
        for (LivingEntity target : enemiesAround(player, center, 12)) {
            pull(target, center, 1.6);
            damage(player, target, 16);
            effect(player, target, MobEffects.LEVITATION, 40, 0);
        }
        burst(player.serverLevel(), ParticleTypes.REVERSE_PORTAL, center, 600, 2.0);
        sound(player, SoundEvents.WARDEN_SONIC_BOOM);
        return true;
    }

    // ---------- Utilitários ----------

    private static boolean isEnemy(ServerPlayer player, LivingEntity target) {
        if (target == player || !target.isAlive() || player.isAlliedTo(target)) {
            return false;
        }
        if (target instanceof Player other) {
            return !other.isSpectator() && !other.isCreative()
                    && player.server.isPvpAllowed() && player.canHarmPlayer(other);
        }
        return target instanceof Enemy || (target instanceof Mob mob && mob.getTarget() == player);
    }

    private static List<LivingEntity> enemiesAround(ServerPlayer player, Vec3 center, double radius) {
        AABB box = new AABB(center, center).inflate(radius);
        return player.level().getEntitiesOfClass(LivingEntity.class, box,
                target -> isEnemy(player, target) && target.distanceToSqr(center) <= radius * radius);
    }

    private static Vec3 lookedPosition(ServerPlayer player, double range) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(range));
        HitResult hit = player.level().clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        LivingEntity entity = lookedEnemy(player, range);
        return entity != null ? entity.position() : hit.getLocation();
    }

    private static LivingEntity lookedEnemy(ServerPlayer player, double range) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(range));
        HitResult block = player.level().clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 limit = block.getLocation();
        AABB box = player.getBoundingBox().expandTowards(limit.subtract(start)).inflate(1);
        EntityHitResult result = ProjectileUtil.getEntityHitResult(player, start, limit, box,
                e -> e instanceof LivingEntity living && isEnemy(player, living), start.distanceToSqr(limit));
        return result != null && result.getEntity() instanceof LivingEntity living ? living : null;
    }

    private static void damage(ServerPlayer player, LivingEntity target, float amount) {
        target.hurt(player.damageSources().indirectMagic(player, player), amount);
    }

    private static void effect(ServerPlayer player, LivingEntity target, MobEffect effect, int ticks, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, ticks, amplifier), player);
    }

    private static void pull(LivingEntity target, Vec3 center, double strength) {
        Vec3 offset = center.subtract(target.position());
        if (offset.lengthSqr() < 0.01) {
            return;
        }
        Vec3 velocity = offset.normalize().scale(strength);
        target.setDeltaMovement(velocity.x, Math.max(0.3, velocity.y), velocity.z);
        target.hurtMarked = true;
    }

    private static void burst(ServerLevel level, ParticleOptions particle, Vec3 pos, int count, double spread) {
        level.sendParticles(particle, pos.x, pos.y + 1, pos.z, count, spread, 0.6, spread, 0.05);
    }

    private static void sound(ServerPlayer player, SoundEvent sound) {
        player.serverLevel().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
