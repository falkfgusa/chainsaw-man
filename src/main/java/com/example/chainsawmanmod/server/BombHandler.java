package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.EffectPacket;
import com.example.chainsawmanmod.network.ModNetwork;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Взрывной гибрид: микро-взрывы, реактивный полёт, направленный взрыв. Блоки не ломаются. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BombHandler {
    private static final double PUNCH_RADIUS = 2.5;
    private static final float PUNCH_DAMAGE = 5.0F;
    private static final int PUNCH_COOLDOWN = 8;
    private static final float FLIGHT_DRAIN = 0.7F;      // 14 крови в секунду
    private static final double FLIGHT_SPEED = 0.9;
    private static final float FLIGHT_DAMAGE = 7.0F;
    private static final int FLIGHT_MAX_AIR = 60;        // дольше сервер кикнул бы за полёт
    private static final int SNIPE_COST = 20;
    private static final int SNIPE_COOLDOWN = 60;
    private static final double SNIPE_RANGE = 20.0;
    private static final double SNIPE_RADIUS = 3.5;
    private static final float SNIPE_DAMAGE = 12.0F;
    private static final float PVP = 0.65F;

    private static final String PUNCH_TAG = ChainsawManMod.MOD_ID + "_bomb_punch";
    private static final String SNIPE_TAG = ChainsawManMod.MOD_ID + "_bomb_snipe";
    private static final String FLIGHT_TAG = ChainsawManMod.MOD_ID + "_bomb_flight";

    private static final Map<UUID, Flight> FLIGHTS = new HashMap<>();

    private static final class Flight {
        int age;
        int airTicks;
        float drain = 1F;
        final Set<UUID> hit = new HashSet<>();
    }

    private BombHandler() {
    }

    static boolean isBomb(Player player) {
        return player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.isTransformedAs(HybridType.BOMB)).orElse(false);
    }

    @SubscribeEvent
    public static void attack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isBomb(player)
                && event.getTarget() instanceof LivingEntity target && CombatHandler.canTarget(player, target)) {
            punch(player, target);
        }
    }

    /** primary получает обычный удар, поэтому взрыв его только поджигает. */
    static void punch(ServerPlayer player, @Nullable LivingEntity primary) {
        if (player.getAttackStrengthScale(0.5F) < 0.5F || onCooldown(player, PUNCH_TAG, PUNCH_COOLDOWN)) {
            return;
        }
        startCooldown(player, PUNCH_TAG);
        Vec3 center;
        if (primary != null) {
            primary.setSecondsOnFire(4);
            center = primary.getBoundingBox().getCenter();
        } else {
            center = aim(player, 2.5);
        }
        blast(player, center, PUNCH_RADIUS, PUNCH_DAMAGE, primary);
    }

    static void snipe(ServerPlayer player, PlayerDevilData data) {
        if (onCooldown(player, SNIPE_TAG, SNIPE_COOLDOWN)) {
            return;
        }
        if (data.getBlood() < SNIPE_COST) {
            message(player, "no_blood");
            return;
        }
        startCooldown(player, SNIPE_TAG);
        Vec3 eye = player.getEyePosition();
        Vec3 limit = aim(player, SNIPE_RANGE);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, limit,
                new AABB(eye, limit).inflate(1.0),
                e -> e instanceof LivingEntity living && CombatHandler.canTarget(player, living));
        Vec3 center = hit != null ? hit.getEntity().getBoundingBox().getCenter() : limit;
        Vec3 line = center.subtract(eye);
        for (int i = 2; i < 12; i++) {
            Vec3 point = eye.add(line.scale(i / 12.0));
            player.serverLevel().sendParticles(ParticleTypes.FLAME, point.x, point.y - 0.2, point.z, 1, 0, 0, 0, 0);
        }
        FinisherHandler.during(player, () -> blast(player, center, SNIPE_RADIUS, SNIPE_DAMAGE, null));
        ExplosionRules.breakBlocks(player, center, 2.5F);
        TransformationHandler.spend(player, data, SNIPE_COST);
    }

    /** Точка взгляда; чуть не доходя до блока, чтобы взрыв не оказался внутри него. */
    private static Vec3 aim(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(range));
        BlockHitResult block = player.level().clip(new ClipContext(eye, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return block.getType() == HitResult.Type.MISS ? end
                : block.getLocation().subtract(player.getLookAngle().scale(0.3));
    }

    private static void blast(ServerPlayer player, Vec3 center, double radius, float damage,
                              @Nullable LivingEntity skip) {
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(radius),
                e -> e != skip && CombatHandler.canTarget(player, e))) {
            if (target.getBoundingBox().distanceToSqr(center) > radius * radius
                    || player.level().clip(new ClipContext(center, target.getBoundingBox().getCenter(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) {
                continue;
            }
            hurt(player, target, damage);
        }
        player.serverLevel().sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 2, 0.4, 0.3, 0.4, 0);
        player.serverLevel().sendParticles(ParticleTypes.FLAME, center.x, center.y, center.z, 24, 0.3, 0.3, 0.3, 0.12);
        player.level().playSound(null, center.x, center.y, center.z,
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.3F);
    }

    private static void hurt(ServerPlayer player, LivingEntity target, float damage) {
        float amount = target instanceof Player ? damage * PVP : damage;
        target.invulnerableTime = 0;
        if (target.hurt(player.damageSources().explosion(player, player), amount)) {
            target.setSecondsOnFire(4);
            Vec3 away = player.position().subtract(target.position());
            target.knockback(0.6, away.x, away.z);
            target.hurtMarked = true;
            CombatHandler.orb(player, target);
        }
    }

    static boolean isFlying(Player player) {
        return !player.level().isClientSide && FLIGHTS.containsKey(player.getUUID());
    }

    static void startFlight(ServerPlayer player, PlayerDevilData data) {
        if (player.isPassenger() || isFlying(player) || onCooldown(player, FLIGHT_TAG, 10)) {
            return;
        }
        if (data.getBlood() < 1) {
            message(player, "no_blood");
            return;
        }
        FLIGHTS.put(player.getUUID(), new Flight());
        ModNetwork.effect(player, EffectPacket.Type.FLIGHT_START, -1, Vec3.ZERO);
    }

    static void stopFlight(Player player) {
        if (FLIGHTS.remove(player.getUUID()) != null && player instanceof ServerPlayer serverPlayer) {
            startCooldown(serverPlayer, FLIGHT_TAG);
            serverPlayer.setDeltaMovement(serverPlayer.getDeltaMovement().scale(0.3));
            serverPlayer.hurtMarked = true;
            ModNetwork.effect(serverPlayer, EffectPacket.Type.FLIGHT_STOP, -1, Vec3.ZERO);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            stopFlight(player);
            return;
        }
        if (isBomb(player)) {
            player.clearFire();
            if (player.tickCount % 8 == 0) {
                player.serverLevel().sendParticles(ParticleTypes.SMOKE,
                        player.getX(), player.getY() + 2.35, player.getZ(), 2, 0.05, 0.05, 0.05, 0.01);
            }
        }
        Flight flight = FLIGHTS.get(player.getUUID());
        if (flight != null) {
            fly(player, flight);
        }
    }

    private static void fly(ServerPlayer player, Flight flight) {
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || !data.isTransformedAs(HybridType.BOMB) || player.isPassenger()) {
            stopFlight(player);
            return;
        }
        flight.drain += FLIGHT_DRAIN;
        int cost = (int) flight.drain;
        if (cost > 0) {
            flight.drain -= cost;
            TransformationHandler.spend(player, data, Math.min(cost, data.getBlood()));
            if (!data.isTransformed()) {
                stopFlight(player);
                return;
            }
        }
        AbilityHandler.protectFall(player);
        Vec3 look = player.getLookAngle();
        double lift = Mth.clamp(look.y, -0.8, 0.8) * FLIGHT_SPEED + 0.04;
        flight.airTicks = player.onGround() ? 0 : flight.airTicks + 1;
        if (flight.airTicks > FLIGHT_MAX_AIR) {
            lift = Math.min(lift, -0.1);
        }
        player.setDeltaMovement(look.x * FLIGHT_SPEED, lift, look.z * FLIGHT_SPEED);
        player.hurtMarked = true;

        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(1.3), e -> CombatHandler.canTarget(player, e))) {
            if (flight.hit.add(target.getUUID())) {
                FinisherHandler.during(player, () -> hurt(player, target, FLIGHT_DAMAGE));
            }
        }
        Vec3 back = player.position().add(0, 1, 0).subtract(look.scale(1.2));
        player.serverLevel().sendParticles(ParticleTypes.FLAME, back.x, back.y, back.z, 8, 0.15, 0.15, 0.15, 0.05);
        if (flight.age % 4 == 0) {
            player.serverLevel().sendParticles(ParticleTypes.EXPLOSION, back.x, back.y, back.z, 1, 0, 0, 0, 0);
            player.level().playSound(null, back.x, back.y, back.z,
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.5F, 1.6F);
        }
        flight.age++;
    }

    /** Полный иммунитет к взрывам и огню в форме. */
    @SubscribeEvent
    public static void immunity(LivingAttackEvent event) {
        if (event.getEntity() instanceof Player player && isBomb(player)
                && (event.getSource().is(DamageTypeTags.IS_EXPLOSION) || event.getSource().is(DamageTypeTags.IS_FIRE))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        stopFlight(event.getEntity());
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        stopFlight(event.getEntity());
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer
                && isFlying(target)) {
            ModNetwork.effectTo(target, viewer, EffectPacket.Type.FLIGHT_START, -1, Vec3.ZERO);
        }
    }

    private static boolean onCooldown(ServerPlayer player, String tag, int ticks) {
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(tag);
        return now >= last && now - last < ticks;
    }

    private static void startCooldown(ServerPlayer player, String tag) {
        player.getPersistentData().putLong(tag, player.level().getGameTime());
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
