package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ModConfigs;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.BloodRules;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.entity.FoxMawEntity;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEffects;
import com.example.chainsawmanmod.registry.ModSounds;
import com.example.chainsawmanmod.registry.ModEntities;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Серверные боевые способности шести контрактов. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ContractHandler {
    private static final double FOX_RANGE = 14.0;
    private static final double BITE_RADIUS = 3.5;
    private static final float BITE_DAMAGE = 30.0F;
    private static final float BITE_PVP_DAMAGE = 14.0F;
    private static final float DODGE_CHANCE = 0.30F;
    private static final int DODGE_WINDOW = 120; // 6 секунд
    private static final String DODGE_TAG = ChainsawManMod.MOD_ID + "_future_dodge_until";
    private static final String CURSE_PREFIX = ChainsawManMod.MOD_ID + "_curse_";
    private static final String DARK_TAG = ChainsawManMod.MOD_ID + "_dark_until";
    private static final DustParticleOptions BLUE_DUST =
            new DustParticleOptions(new Vector3f(0.2F, 0.5F, 1.0F), 1.2F);

    private ContractHandler() {}

    static void activate(ServerPlayer player, PlayerDevilData data, int slot) {
        if (data.isHybrid()) {
            ContractSlotHandler.denyHybrid(player);
            return;
        }
        // Охотник занимает оба слота: C — шквал клинков, X — боевая концентрация
        if (data.hasContract(DevilContract.MASTER_HUNTER)) {
            HunterContractHandler.use(player, data, slot);
            return;
        }
        DevilContract contract = data.contractIn(slot);
        if (contract == null) { message(player, "slot_empty"); return; }
        if (!contract.active()) { message(player, "passive_contract"); return; }
        if (data.cooldownTicks(contract) > 0) { message(player, "contract_cooldown"); return; }

        boolean used = switch (contract) {
            case FOX -> { summonFox(player); yield true; }
            case CURSE -> curseNeedle(player);
            case GHOST -> ghostHand(player);
            case DARKNESS -> { darkness(player); yield true; }
            case ANGEL -> AngelHandler.summon(player);
            case FALLING -> FallingHandler.launch(player);
            default -> false;
        };
        if (used) {
            data.startCooldown(contract);
            ModNetwork.sync(player);
        }
    }

    private static void summonFox(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(FOX_RANGE));
        Vec3 stop = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, stop,
                new AABB(eye, stop).inflate(1.2),
                e -> e instanceof LivingEntity living && CombatHandler.canTarget(player, living));
        Vec3 target = hit != null ? hit.getEntity().position() : stop;
        FoxMawEntity maw = new FoxMawEntity(ModEntities.FOX_MAW.get(), player.level());
        maw.setOwner(player);
        maw.moveTo(target.x, target.y, target.z, player.getYRot(), 0F);
        player.level().addFreshEntity(maw);
        player.level().playSound(null, target.x, target.y, target.z,
                ModSounds.FOX_ROAR.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
        player.level().playSound(null, target.x, target.y, target.z,
                SoundEvents.FOX_SCREECH, SoundSource.PLAYERS, 2.0F, 0.5F);
    }

    public static void bite(FoxMawEntity maw, ServerPlayer owner) {
        Vec3 center = maw.position().add(0, 1.0, 0);
        for (LivingEntity target : maw.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(BITE_RADIUS), e -> CombatHandler.canTarget(owner, e))) {
            target.hurt(owner.damageSources().indirectMagic(maw, owner),
                    target instanceof Player ? BITE_PVP_DAMAGE : BITE_DAMAGE);
        }
        owner.serverLevel().sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 60, 1.5, 0.8, 1.5, 0.05);
        owner.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z, 6, 1.0, 0.5, 1.0, 0);
        maw.level().playSound(null, center.x, center.y, center.z,
                ModSounds.FOX_BITE.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
        maw.level().playSound(null, center.x, center.y, center.z,
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.7F, 1.4F);
    }

    /** Игла проклятия: hitscan-трасса с наглядными тремя стадиями метки. */
    private static boolean curseNeedle(ServerPlayer player) {
        LivingEntity target = rayTarget(player, 24.0);
        if (target == null) { message(player, "no_target"); return false; }
        String key = CURSE_PREFIX + player.getUUID();
        int count = target.getPersistentData().getInt(key) + 1;
        if (count > 3) count = 1;
        target.getPersistentData().putInt(key, count);
        target.getPersistentData().putLong(key + "_time", player.level().getGameTime() + 200);
        Vec3 pos = target.position().add(0, target.getBbHeight() * 0.6, 0);
        player.serverLevel().sendParticles(ParticleTypes.SOUL, pos.x, pos.y, pos.z,
                14 + count * 5, 0.45, 0.5, 0.45, 0.03);
        player.serverLevel().sendParticles(ParticleTypes.CRIT, pos.x, pos.y, pos.z,
                count * 4, 0.35, 0.4, 0.35, 0.2);
        player.serverLevel().sendParticles(ParticleTypes.ENCHANTED_HIT, pos.x, pos.y, pos.z,
                8, 0.35, 0.35, 0.35, 0.2);
        player.level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.TRIDENT_HIT,
                SoundSource.PLAYERS, 0.8F, 0.8F + count * 0.2F);
        if (count == 3) {
            target.getPersistentData().remove(key);
            target.getPersistentData().remove(key + "_time");
            float damage = Math.min(target.getMaxHealth() * 0.40F, target.getType().is(net.minecraftforge.common.Tags.EntityTypes.BOSSES)
                    ? Math.max(20.0F, target.getMaxHealth() * 0.10F) : target.getMaxHealth() * 0.40F);
            target.hurt(player.damageSources().indirectMagic(player, player), damage);
            player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, pos.x, pos.y, pos.z, 20, 0.8, 0.8, 0.8, 0.1);
            player.level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.WARDEN_SONIC_BOOM,
                    SoundSource.PLAYERS, 1.0F, 1.3F);
        } else {
            target.hurt(player.damageSources().indirectMagic(player, player), 2.0F);
            message(player, "curse_mark_" + count);
        }
        return true;
    }

    private static boolean ghostHand(ServerPlayer player) {
        if (player.isShiftKeyDown()) {
            LivingEntity target = rayTarget(player, 16.0);
            if (target == null) { message(player, "no_target"); return false; }
            target.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 60, 1));
            target.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 60, 1));
            target.getPersistentData().putLong(ChainsawManMod.MOD_ID + "_ghost_choke",
                    player.level().getGameTime() + 60);
            target.hurt(player.damageSources().magic(), 3.0F * ModConfigs.damage());
            player.serverLevel().sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + 1, target.getZ(),
                    35, 0.5, 0.8, 0.5, 0.03);
        } else {
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(10.0), e -> CombatHandler.canTarget(player, e))) {
                Vec3 away = target.position().subtract(player.position()).normalize();
                target.setDeltaMovement(away.scale(1.65).add(0, 0.45, 0));
                target.hurtMarked = true;
                target.hurt(player.damageSources().magic(), 5.0F * ModConfigs.damage());
            }
            player.serverLevel().sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 1, player.getZ(),
                    70, 2.0, 0.8, 2.0, 0.12);
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.0F, 0.65F);
        return true;
    }

    private static void darkness(ServerPlayer player) {
        long until = player.level().getGameTime() + 160;
        player.getPersistentData().putLong(DARK_TAG, until);
        player.serverLevel().sendParticles(ParticleTypes.ASH, player.getX(), player.getY() + 1, player.getZ(),
                120, 10, 3, 10, 0.03);
        player.serverLevel().sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1, player.getZ(),
                90, 8, 2, 8, 0.04);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 2.0F, 0.7F);
    }

    private static LivingEntity rayTarget(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(range));
        Vec3 clipped = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, clipped,
                new AABB(eye, clipped).inflate(1.0),
                e -> e instanceof LivingEntity living && CombatHandler.canTarget(player, living));
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    /** Уклонение Будущего: 30%, без крови, внутренний КД 6 секунд. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void dodge(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0
                || !BloodRules.hasFuture(player)) return;
        var source = event.getSource();
        if (player.getAbilities().invulnerable || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || player.isDamageSourceBlocked(source)) return;
        long now = player.level().getGameTime();
        if (player.getPersistentData().getLong(DODGE_TAG) > now
                || player.getRandom().nextFloat() >= DODGE_CHANCE) return;
        event.setCanceled(true);
        player.getPersistentData().putLong(DODGE_TAG, now + DODGE_WINDOW);
        Vec3 away = source.getEntity() != null
                ? player.position().subtract(source.getEntity().position()).multiply(1, 0, 1).normalize()
                : new Vec3(-player.getLookAngle().z, 0, player.getLookAngle().x);
        double side = player.getRandom().nextBoolean() ? 0.8 : -0.8;
        player.serverLevel().sendParticles(BLUE_DUST, player.getX(), player.getY() + 1, player.getZ(),
                35, 0.35, 0.65, 0.35, 0);
        player.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1, player.getZ(),
                12, 0.3, 0.5, 0.3, 0.02);
        player.setDeltaMovement(-away.z * side, 0.25, away.x * side);
        player.hurtMarked = true;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    @SubscribeEvent
    public static void tick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player) || !player.isAlive()) return;
        long now = player.level().getGameTime();
        long darkUntil = player.getPersistentData().getLong(DARK_TAG);
        if (darkUntil > now) {
            player.serverLevel().sendParticles(ParticleTypes.ASH, player.getX(), player.getY() + 1.0, player.getZ(),
                    4, 10, 3, 10, 0.01);
            for (LivingEntity enemy : player.level().getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(10), e -> e != player && CombatHandler.canTarget(player, e))) {
                enemy.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 45, 0, true, false));
                enemy.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER, 45, 0, true, false));
            }
        } else if (darkUntil != 0) {
            player.getPersistentData().remove(DARK_TAG);
        }
        // Третий удар и удушение имеют серверную очистку истёкших меток.
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(32))) {
            var tag = entity.getPersistentData();
            for (String key : tag.getAllKeys()) {
                if (key.startsWith(CURSE_PREFIX) && key.endsWith("_time")
                        && tag.getLong(key) <= now) {
                    tag.remove(key);
                    tag.remove(key.substring(0, key.length() - 5));
                }
            }
        }
    }

    /** Удушающий урон продолжается все 3 секунды, даже если цель улетела далеко вверх. */
    @SubscribeEvent
    public static void ghostChokeTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        String key = ChainsawManMod.MOD_ID + "_ghost_choke";
        long until = entity.getPersistentData().getLong(key);
        if (until <= 0) return;
        if (entity.level().getGameTime() >= until) {
            entity.getPersistentData().remove(key);
            return;
        }
        if (entity.tickCount % 10 == 0) {
            entity.hurt(entity.damageSources().magic(), ModConfigs.damage());
            if (entity.level() instanceof net.minecraft.server.level.ServerLevel level) {
                level.sendParticles(ParticleTypes.SOUL, entity.getX(), entity.getY() + 1, entity.getZ(),
                        5, 0.25, 0.35, 0.25, 0.02);
            }
        }
    }

    @SubscribeEvent
    public static void darknessHeal(net.minecraftforge.event.entity.living.LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || player.getPersistentData().getLong(DARK_TAG) <= player.level().getGameTime()) return;
        player.heal(Math.min(2.0F, event.getAmount() * 0.20F));
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
