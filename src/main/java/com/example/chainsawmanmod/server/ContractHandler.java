package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.advancement.ModAdvancements;
import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.BloodRules;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.entity.FoxMawEntity;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModSounds;
import com.example.chainsawmanmod.registry.ModEntities;
import com.example.chainsawmanmod.registry.ModItems;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Контракты: пасть Лисы и уклонение Будущего. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ContractHandler {
    private static final double FOX_RANGE = 12.0;
    private static final double BITE_RADIUS = 3.5;
    private static final float BITE_DAMAGE = 30.0F;
    private static final float BITE_PVP_DAMAGE = 14.0F; // урон игнорирует броню
    private static final double HEALTH_PRICE = 4.0;
    private static final int PRICE_TICKS = 600;
    private static final UUID PRICE_ID = UUID.fromString("6f1c2a40-3b1e-4c59-9d0a-1a7b5e2f9c04");
    private static final String PRICE_TAG = ChainsawManMod.MOD_ID + "_fox_until";

    private static final float DODGE_CHANCE = 0.25F;
    private static final int DODGE_COST = 5;
    private static final int DODGE_WINDOW = 10;
    private static final String DODGE_TAG = ChainsawManMod.MOD_ID + "_dodge_until";
    private static final DustParticleOptions BLUE_DUST =
            new DustParticleOptions(new Vector3f(0.2F, 0.5F, 1.0F), 1.2F);

    private ContractHandler() {
    }

    public static void sign(ServerPlayer player, PlayerDevilData data, DevilContract contract) {
        ModAdvancements.award(player, ModAdvancements.PRICE_OF_POWER);
        if (!data.hasContract(contract)) {
            data.setContract(contract, true);
            ModNetwork.sync(player);
            message(player, "signed_" + contract.id());
        }
    }

    /** Клавиша C: подписанный контракт или амулет в инвентаре. */
    static void foxKey(ServerPlayer player, PlayerDevilData data) {
        if (data.hasContract(DevilContract.FOX)
                || player.getInventory().countItem(ModItems.FOX_CONTRACT.get()) > 0) {
            summonFox(player);
        } else {
            message(player, "no_contract");
        }
    }

    public static void summonFox(ServerPlayer player) {
        if (player.isSpectator()) {
            return;
        }
        long left = player.getPersistentData().getLong(PRICE_TAG) - player.level().getGameTime();
        if (left > 0 && left <= PRICE_TICKS) {
            message(player, "fox_cooldown");
            return;
        }
        if (player.getMaxHealth() <= HEALTH_PRICE) {
            message(player, "fox_too_weak");
            return;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 end = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(FOX_RANGE)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end,
                new AABB(eye, end).inflate(1.0),
                e -> e instanceof LivingEntity living && CombatHandler.canTarget(player, living));
        Vec3 target = hit != null ? hit.getEntity().position() : end;

        FoxMawEntity maw = new FoxMawEntity(ModEntities.FOX_MAW.get(), player.level());
        maw.setOwner(player);
        maw.moveTo(target.x, target.y, target.z, player.getYRot(), 0F);
        player.level().addFreshEntity(maw);
        player.level().playSound(null, target.x, target.y, target.z,
                ModSounds.FOX_ROAR.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
        player.level().playSound(null, target.x, target.y, target.z,
                SoundEvents.FOX_SCREECH, SoundSource.PLAYERS, 2.0F, 0.5F);

        player.getPersistentData().putLong(PRICE_TAG, player.level().getGameTime() + PRICE_TICKS);
        updatePrice(player);
        ModAdvancements.award(player, ModAdvancements.PRICE_OF_POWER);
    }

    public static void bite(FoxMawEntity maw, ServerPlayer owner) {
        Vec3 center = maw.position().add(0, 1.0, 0);
        for (LivingEntity target : maw.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(BITE_RADIUS), e -> CombatHandler.canTarget(owner, e))) {
            target.hurt(owner.damageSources().indirectMagic(maw, owner),
                    target instanceof Player ? BITE_PVP_DAMAGE : BITE_DAMAGE);
        }
        owner.serverLevel().sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 60, 1.5, 0.8, 1.5, 0.05);
        owner.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,
                center.x, center.y, center.z, 6, 1.0, 0.5, 1.0, 0);
        maw.level().playSound(null, center.x, center.y, center.z,
                ModSounds.FOX_BITE.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
        maw.level().playSound(null, center.x, center.y, center.z,
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.7F, 1.4F);
    }

    /** Временный модификатор не сохраняется, поэтому восстанавливается по метке времени. */
    private static void updatePrice(ServerPlayer player) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) {
            return;
        }
        long left = player.getPersistentData().getLong(PRICE_TAG) - player.level().getGameTime();
        boolean active = left > 0 && left <= PRICE_TICKS;
        boolean present = health.getModifier(PRICE_ID) != null;
        if (active && !present) {
            health.addTransientModifier(new AttributeModifier(PRICE_ID, "Fox contract price",
                    -HEALTH_PRICE, AttributeModifier.Operation.ADDITION));
            if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        } else if (!active && present) {
            health.removeModifier(PRICE_ID);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.isAlive()) {
            updatePrice(player);
        }
    }

    /** 25% уклониться от атаки существа. Падение, огонь и яд не считаются атакой. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void dodge(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0) {
            return;
        }
        var source = event.getSource();
        if (source.getEntity() == null || source.getEntity() == player || player.getAbilities().invulnerable
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || player.isDamageSourceBlocked(source)) {
            return;
        }
        long now = player.level().getGameTime();
        long left = player.getPersistentData().getLong(DODGE_TAG) - now;
        if (left > 0 && left <= DODGE_WINDOW) {
            event.setCanceled(true); // всё ещё в отскоке
            return;
        }
        if (player.invulnerableTime > 10 || !BloodRules.hasFuture(player)
                || player.getRandom().nextFloat() >= DODGE_CHANCE) {
            return;
        }
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || data.getBlood() < DODGE_COST) {
            return;
        }
        event.setCanceled(true);
        player.getPersistentData().putLong(DODGE_TAG, now + DODGE_WINDOW);
        TransformationHandler.spend(player, data, DODGE_COST);

        Vec3 away = player.position().subtract(source.getEntity().position()).multiply(1, 0, 1).normalize();
        double side = player.getRandom().nextBoolean() ? 0.6 : -0.6;
        particles(player);
        player.setDeltaMovement(-away.z * side, 0.25, away.x * side);
        player.hurtMarked = true;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    private static void particles(ServerPlayer player) {
        player.serverLevel().sendParticles(BLUE_DUST,
                player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.3, 0.6, 0.3, 0);
        player.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
