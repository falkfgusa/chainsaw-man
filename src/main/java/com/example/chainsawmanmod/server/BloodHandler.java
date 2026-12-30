package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.ModConfigs;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.registry.ModEffects;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Гибрид Крови: Кровавый Молот (V) и Кровавый Ливень (G). */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BloodHandler {
    static final int HAMMER_COOLDOWN = 80;
    static final int RAIN_COOLDOWN = 120;
    private static final int HAMMER_COST = 20;
    private static final int RAIN_COST = 25;
    private static final double HAMMER_RADIUS = 4.0;
    private static final float HAMMER_DAMAGE = 16.0F;
    private static final int RAIN_TICKS = 30;
    private static final int RAIN_INTERVAL = 3;
    private static final double RAIN_RADIUS = 3.0;
    private static final double RAIN_HEIGHT = 5.0;
    private static final float RAIN_DAMAGE = 2.5F;
    private static final float PVP = 0.6F;

    private static final class Rain {
        final ResourceKey<Level> dimension;
        final Vec3 ground;
        int age;

        Rain(ResourceKey<Level> dimension, Vec3 ground) {
            this.dimension = dimension;
            this.ground = ground;
        }
    }

    private static final Map<UUID, Rain> RAINS = new HashMap<>();
    private static boolean smashing;

    private BloodHandler() {}

    static boolean isSmashing() {
        return smashing;
    }

    static void stop(ServerPlayer player) {
        RAINS.remove(player.getUUID());
    }

    /** Проверяет КД и кровь, при успехе списывает их. */
    private static boolean pay(ServerPlayer player, PlayerDevilData data, String suffix, int cooldown, int cost) {
        String tag = ChainsawManMod.MOD_ID + suffix;
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(tag);
        if (last > 0 && now >= last && now - last < cooldown) return false;
        if (data.getBlood() < cost) {
            player.displayClientMessage(Component.translatable("message." + ChainsawManMod.MOD_ID + ".no_blood"), true);
            return false;
        }
        player.getPersistentData().putLong(tag, now);
        TransformationHandler.spend(player, data, cost);
        return true;
    }

    static void hammer(ServerPlayer player, PlayerDevilData data) {
        if (!pay(player, data, "_blood_hammer", HAMMER_COOLDOWN, HAMMER_COST)) return;
        ServerLevel level = player.serverLevel();
        Vec3 look = Vec3.directionFromRotation(0F, player.getYRot());
        player.swing(InteractionHand.MAIN_HAND, true);

        smashing = true;
        try {
            FinisherHandler.during(player, () -> {
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(HAMMER_RADIUS), e -> CombatHandler.canTarget(player, e))) {
                    Vec3 to = target.position().subtract(player.position());
                    Vec3 flat = to.multiply(1, 0, 1);
                    if (to.lengthSqr() > HAMMER_RADIUS * HAMMER_RADIUS || !player.hasLineOfSight(target)
                            || (flat.lengthSqr() > 1.0 && flat.normalize().dot(look) < 0)) continue;
                    if (target instanceof Player other && other.isBlocking()) {
                        other.getCooldowns().addCooldown(Items.SHIELD, 100);
                        other.stopUsingItem();
                    }
                    target.invulnerableTime = 0;
                    float damage = HAMMER_DAMAGE * ModConfigs.damage() * (target instanceof Player ? PVP : 1F);
                    if (target.hurt(player.damageSources().playerAttack(player), damage)) {
                        target.setDeltaMovement(look.x * 0.3, 0.9, look.z * 0.3);
                        target.hurtMarked = true;
                        target.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), 100, 0), player);
                    }
                }
            });
        } finally {
            smashing = false;
        }

        Vec3 hit = player.position().add(look.scale(2.0));
        BlockState ground = level.getBlockState(player.blockPosition().below());
        if (!ground.isAir()) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                    hit.x, hit.y + 0.2, hit.z, 120, 1.6, 0.2, 1.6, 0.15);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, hit.x, hit.y + 0.3, hit.z, 5, 1.2, 0.2, 1.2, 0);
        level.sendParticles(CombatHandler.BLOOD_DUST, hit.x, hit.y + 0.6, hit.z, 150, 1.6, 0.5, 1.6, 0);
        sound(level, hit, SoundEvents.GENERIC_EXPLODE, 1.0F, 0.7F);
        sound(level, hit, SoundEvents.ANVIL_LAND, 0.7F, 0.5F);
    }

    static void rain(ServerPlayer player, PlayerDevilData data) {
        if (!pay(player, data, "_blood_rain", RAIN_COOLDOWN, RAIN_COST)) return;
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(24.0)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end,
                new AABB(eye, end).inflate(1.0),
                e -> e instanceof LivingEntity living && CombatHandler.canTarget(player, living));
        Vec3 ground = hit != null ? hit.getEntity().position()
                : player.position().add(Vec3.directionFromRotation(0F, player.getYRot()).scale(4.0));
        RAINS.put(player.getUUID(), new Rain(player.level().dimension(), ground));
        sound(player.serverLevel(), ground, SoundEvents.EVOKER_CAST_SPELL, 1.2F, 0.6F);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Rain rain = RAINS.get(player.getUUID());
        if (rain == null) return;
        if (!player.isAlive() || player.isSpectator() || player.level().dimension() != rain.dimension
                || rain.age >= RAIN_TICKS) {
            RAINS.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        Vec3 ground = rain.ground;
        level.sendParticles(CombatHandler.BLOOD_DUST, ground.x, ground.y + RAIN_HEIGHT, ground.z,
                40, RAIN_RADIUS * 0.45, 0.25, RAIN_RADIUS * 0.45, 0);
        if (rain.age % RAIN_INTERVAL == 0) needles(player, level, ground);
        rain.age++;
    }

    private static void needles(ServerPlayer player, ServerLevel level, Vec3 ground) {
        // Иглы: короткие вертикальные штрихи из частиц по всей высоте
        for (int i = 0; i < 10; i++) {
            double x = ground.x + (player.getRandom().nextDouble() - 0.5) * RAIN_RADIUS * 2;
            double z = ground.z + (player.getRandom().nextDouble() - 0.5) * RAIN_RADIUS * 2;
            double y = ground.y + 0.3 + player.getRandom().nextDouble() * (RAIN_HEIGHT - 1.0);
            for (int k = 0; k < 4; k++) {
                level.sendParticles(CombatHandler.BLOOD_DUST, x, y + k * 0.18, z, 1, 0, 0, 0, 0);
            }
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, x, ground.y + 0.2, z, 1, 0, 0, 0, 0);
        }
        sound(level, ground, SoundEvents.TRIDENT_HIT, 0.6F, 1.6F);
        AABB area = new AABB(ground, ground).inflate(RAIN_RADIUS, 0, RAIN_RADIUS)
                .expandTowards(0, RAIN_HEIGHT, 0).expandTowards(0, -1, 0);
        FinisherHandler.during(player, () -> {
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                    e -> CombatHandler.canTarget(player, e))) {
                target.invulnerableTime = 0;
                float damage = RAIN_DAMAGE * ModConfigs.damage() * (target instanceof Player ? PVP : 1F);
                Vec3 motion = target.getDeltaMovement();
                if (target.hurt(player.damageSources().indirectMagic(player, player), damage)) {
                    target.setDeltaMovement(motion);
                    target.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), 80, 0), player);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), player);
                }
            }
        });
    }

    /** Молот пробивает щиты мобов и игроков. */
    @SubscribeEvent
    public static void shield(ShieldBlockEvent event) {
        if (smashing) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        RAINS.remove(event.getEntity().getUUID());
    }

    private static void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }
}
