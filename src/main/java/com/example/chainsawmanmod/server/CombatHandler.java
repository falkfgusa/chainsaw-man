package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.capability.HybridType;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.BloodRules;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.entity.BloodOrbEntity;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Бой в форме, кровотечение, добыча крови, срезание листвы. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CombatHandler {
    private static final double SWEEP_RADIUS = 3.5;
    private static final double SWEEP_COS = 0.5; // веер 120 градусов
    private static final int BLEED_TICKS = 100;
    private static final int ORB_COOLDOWN = 10;
    private static final String ORB_TAG = ChainsawManMod.MOD_ID + "_orb_time";
    static final DustParticleOptions BLOOD_DUST =
            new DustParticleOptions(new Vector3f(0.7F, 0.0F, 0.02F), 1.2F);

    private CombatHandler() {
    }

    /** В форме, либо посреди вихря. */
    private static boolean isDevilAttacker(Player player) {
        return AbilityHandler.isSpinning(player) || player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.isTransformedAs(HybridType.CHAINSAW)).orElse(false);
    }

    static boolean bloodless(LivingEntity entity) {
        return entity instanceof AbstractSkeleton || entity instanceof SkeletonHorse
                || entity instanceof AbstractGolem || entity instanceof ArmorStand;
    }

    static boolean canTarget(ServerPlayer player, LivingEntity target) {
        if (target == player || !target.isAlive() || target.isSpectator() || target instanceof ArmorStand
                || !target.isAttackable()) {
            return false;
        }
        if (target instanceof TamableAnimal pet && pet.isOwnedBy(player)) {
            return false;
        }
        return !(target instanceof Player other)
                || (player.server.isPvpAllowed() && player.canHarmPlayer(other));
    }

    /** Удар по существу: ванильный урон основной цели плюс веер по остальным. */
    @SubscribeEvent
    public static void attack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isDevilAttacker(player)) {
            sweep(player, event.getTarget());
        }
    }

    /** ЛКМ мимо существ (приходит пакетом SLASH). */
    static void slash(ServerPlayer player) {
        if (BombHandler.isBomb(player)) {
            BombHandler.punch(player, null);
        } else if (isDevilAttacker(player)) {
            sweep(player, null);
        }
    }

    private static void sweep(ServerPlayer player, Entity primary) {
        float charge = player.getAttackStrengthScale(0.5F);
        if (charge < 0.5F) {
            return; // защита от спама кликами
        }
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.2F + charge * charge * 0.8F);
        Vec3 eye = player.getEyePosition();
        Vec3 look = Vec3.directionFromRotation(0F, player.getYRot());
        ModNetwork.slashToOthers(player);

        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(SWEEP_RADIUS), e -> e != primary && canTarget(player, e))) {
            if (target.getBoundingBox().distanceToSqr(eye) > SWEEP_RADIUS * SWEEP_RADIUS
                    || !player.hasLineOfSight(target)) {
                continue;
            }
            Vec3 to = target.position().subtract(player.position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 0.5 && to.normalize().dot(look) < SWEEP_COS) {
                continue;
            }
            if (target.hurt(player.damageSources().playerAttack(player), damage)) {
                target.knockback(0.4, -look.x, -look.z);
            }
        }

        Vec3 front = player.position().add(look.scale(1.8)).add(0, 1.1, 0);
        player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y, front.z, 3, 0.8, 0.1, 0.8, 0);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8F, 0.7F);
    }

    @SubscribeEvent
    public static void damage(LivingDamageEvent event) {
        DamageSource source = event.getSource();
        LivingEntity victim = event.getEntity();
        if (!(source.getDirectEntity() instanceof ServerPlayer player) || victim == player
                || !source.is(DamageTypes.PLAYER_ATTACK) || event.getAmount() <= 0) {
            return;
        }
        if (isDevilAttacker(player)) {
            victim.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), BLEED_TICKS, 0), player);
            player.serverLevel().sendParticles(BLOOD_DUST, victim.getX(), victim.getY(0.6), victim.getZ(),
                    16, 0.3, 0.3, 0.3, 0);
            player.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                    SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 0.6F);
        }
        orb(player, victim);
        // Гибрид Крови: дополнительный шанс выбить сферу ударом в форме
        if (!BloodHandler.isSmashing() && !bloodless(victim) && player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.isTransformedAs(HybridType.BLOOD)).orElse(false)
                && player.getRandom().nextFloat() < 0.35F) {
            BloodOrbEntity.spawn(victim, player);
        }
    }

    /** Сфера крови за попадание, не чаще раза в ORB_COOLDOWN на цель. */
    static void orb(ServerPlayer player, LivingEntity victim) {
        long now = victim.level().getGameTime();
        if (BloodRules.usesBlood(player) && !bloodless(victim)
                && now - victim.getPersistentData().getLong(ORB_TAG) >= ORB_COOLDOWN) {
            victim.getPersistentData().putLong(ORB_TAG, now);
            BloodOrbEntity.spawn(victim, player);
        }
    }

    /** getKillCredit засчитывает и смерть от кровотечения после удара. */
    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!victim.level().isClientSide && victim.getKillCredit() instanceof ServerPlayer player
                && player != victim && BloodRules.usesBlood(player) && !bloodless(victim)) {
            BloodOrbEntity.spawn(victim, player);
            BloodOrbEntity.spawn(victim, player);
        }
    }

    /** Атаки в форме пробивают щиты. */
    @SubscribeEvent
    public static void shield(ShieldBlockEvent event) {
        DamageSource source = event.getDamageSource();
        if (source.getDirectEntity() instanceof ServerPlayer player && isDevilAttacker(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player
                && player.isAlive() && !player.isSpectator() && player.mayBuild() && player.tickCount % 2 == 0
                && (AbilityHandler.isSpinning(player) || (player.isSprinting() && isDevilAttacker(player)))) {
            cutFoliage(player);
        }
    }

    private static void cutFoliage(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos feet = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-1, 0, -1), feet.offset(1, 2, 1))) {
            BlockState state = level.getBlockState(pos);
            // Листву, поставленную игроком, не трогаем
            boolean leaves = state.is(BlockTags.LEAVES)
                    && !(state.hasProperty(LeavesBlock.PERSISTENT) && state.getValue(LeavesBlock.PERSISTENT));
            boolean grass = state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                    || state.is(Blocks.LARGE_FERN) || state.is(Blocks.DEAD_BUSH);
            if ((leaves || grass) && level.mayInteract(player, pos)
                    && !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos.immutable(), state, player))) {
                level.destroyBlock(pos, true, player);
            }
        }
    }
}
