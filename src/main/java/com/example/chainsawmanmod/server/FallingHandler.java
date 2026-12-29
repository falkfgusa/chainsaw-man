package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ModConfigs;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Контракт Падения: подброс и удар об землю; плата: урон от падения +50%. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FallingHandler {
    private static final double RADIUS = 10.0;
    private static final int RISE_TICKS = 30;
    private static final int TIMEOUT = 70;
    private static final float DAMAGE = 16.0F;
    private static final float PVP_DAMAGE = 9.0F;

    private static final List<Slam> SLAMS = new ArrayList<>();

    private static final class Slam {
        final ServerPlayer owner;
        final LivingEntity target;
        int age;

        Slam(ServerPlayer owner, LivingEntity target) {
            this.owner = owner;
            this.target = target;
        }
    }

    private FallingHandler() {
    }

    static boolean launch(ServerPlayer player) {
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(RADIUS),
                e -> CombatHandler.canTarget(player, e) && player.distanceTo(e) <= RADIUS
                        && !e.getType().is(Tags.EntityTypes.BOSSES));
        if (targets.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message." + ChainsawManMod.MOD_ID + ".no_target"), true);
            return false;
        }
        for (LivingEntity target : targets) {
            target.stopRiding();
            // Уровень 11: около 14 блоков за 1,5 секунды
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, RISE_TICKS, 10));
            SLAMS.removeIf(slam -> slam.target == target);
            SLAMS.add(new Slam(player, target));
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, 1.5F, 0.5F);
        return true;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Iterator<Slam> iterator = SLAMS.iterator();
        List<Slam> landed = new ArrayList<>();
        while (iterator.hasNext()) {
            Slam slam = iterator.next();
            LivingEntity target = slam.target;
            if (!target.isAlive() || target.isRemoved()) {
                iterator.remove();
                continue;
            }
            slam.age++;
            target.fallDistance = 0;
            if (slam.age < RISE_TICKS) {
                continue;
            }
            if (slam.age > RISE_TICKS + 1 && (target.onGround() || target.isInWater() || slam.age >= TIMEOUT)) {
                iterator.remove();
                landed.add(slam);
                continue;
            }
            target.removeEffect(MobEffects.LEVITATION);
            Vec3 motion = target.getDeltaMovement();
            target.setDeltaMovement(motion.x * 0.5, -3.0, motion.z * 0.5);
            target.hurtMarked = true;
        }
        landed.forEach(FallingHandler::impact);
    }

    private static void impact(Slam slam) {
        LivingEntity target = slam.target;
        target.setLastHurtByPlayer(slam.owner);
        target.invulnerableTime = 0;
        target.hurt(target.damageSources().fall(), (target instanceof Player ? PVP_DAMAGE : DAMAGE) * ModConfigs.damage());
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
        if (target.level() instanceof net.minecraft.server.level.ServerLevel level) {
            level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY(), target.getZ(), 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.CLOUD, target.getX(), target.getY(), target.getZ(), 20, 0.6, 0.1, 0.6, 0.1);
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7F, 0.6F);
        }
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        // Урон за подброс наносит impact(), ванильное падение не суммируется
        if (SLAMS.stream().anyMatch(slam -> slam.target == entity)) {
            event.setCanceled(true);
        } else if (entity instanceof Player && entity.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.hasContract(DevilContract.FALLING)).orElse(false)) {
            event.setDamageMultiplier(event.getDamageMultiplier() * 1.5F);
        }
    }
}
