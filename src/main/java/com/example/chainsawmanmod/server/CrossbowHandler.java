package com.example.chainsawmanmod.server;

import java.util.EnumSet;
import net.minecraft.world.entity.RelativeMovement;

import net.minecraft.core.particles.SimpleParticleType;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.EffectPacket;
import com.example.chainsawmanmod.network.ModNetwork;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Гибрид Арбалета: мгновенные болты, шквал в зависании, блиц-рывок. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CrossbowHandler {
    private static final ResourceKey<DamageType> BOLT = ResourceKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation(ChainsawManMod.MOD_ID, "bolt"));
    private static final float PVP = 0.65F;
    private static final double SHOT_RANGE = 40.0;
    private static final float SHOT_DAMAGE = 8.0F;
    private static final int SHOT_COOLDOWN = 5;
    private static final float BARRAGE_DRAIN = 0.75F;    // 15 крови в секунду
    private static final float BARRAGE_DAMAGE = 2.5F;
    private static final double BARRAGE_RANGE = 24.0;
    private static final int BARRAGE_MAX_AIR = 60;       // дольше сервер кикнул бы за полёт
    private static final int BLITZ_COST = 18;
    private static final int BLITZ_COOLDOWN = 80;
    private static final double BLITZ_DISTANCE = 12.0;
    private static final int BLITZ_DELAY = 6;            // 0.3 секунды
    private static final float BLITZ_DAMAGE = 16.0F;

    private static final String SHOT_TAG = ChainsawManMod.MOD_ID + "_bolt_shot";
    private static final String BARRAGE_TAG = ChainsawManMod.MOD_ID + "_barrage";
    private static final String BLITZ_TAG = ChainsawManMod.MOD_ID + "_blitz";

    private static final Map<UUID, Barrage> BARRAGES = new HashMap<>();
    private static final Map<UUID, Blitz> BLITZES = new HashMap<>();

    private static final class Barrage {
        int age;
        int airTicks;
        float drain = 1F;
    }

    private static final class Blitz {
        final List<LivingEntity> targets;
        int ticks = BLITZ_DELAY;

        Blitz(List<LivingEntity> targets) {
            this.targets = targets;
        }
    }

    private static final int GLIDE_TICKS = 4;
    private static final Map<UUID, Glide> GLIDES = new HashMap<>();

    private static final class Glide {
        final List<Vec3> path;
        int tick;

        Glide(List<Vec3> path) {
            this.path = path;
        }
    }

    private CrossbowHandler() {
    }

    static boolean isCrossbow(Player player) {
        return player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.isTransformedAs(HybridType.CROSSBOW)).orElse(false);
    }

    static void shoot(ServerPlayer player) {
        if (!isCrossbow(player) || !player.getMainHandItem().isEmpty() || isBarraging(player)
                || onCooldown(player, SHOT_TAG, SHOT_COOLDOWN)) {
            return;
        }
        startCooldown(player, SHOT_TAG);
        bolt(player, player.getLookAngle(), SHOT_RANGE, SHOT_DAMAGE);
        player.swing(InteractionHand.MAIN_HAND, true);
        sound(player, SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.5F);
    }

    /** Мгновенный болт по прямой: первая цель до ближайшего блока. */
    private static void bolt(ServerPlayer player, Vec3 direction, double range, float damage) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.level().clip(new ClipContext(eye, eye.add(direction.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end,
                new AABB(eye, end).inflate(1.0),
                e -> e instanceof LivingEntity living && CombatHandler.canTarget(player, living));
        if (hit != null && hit.getEntity() instanceof LivingEntity target) {
            end = target.getBoundingBox().getCenter();
            target.invulnerableTime = 0;
            DamageSource source = new DamageSource(player.level().registryAccess()
                    .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BOLT), player);
            if (target.hurt(source, target instanceof Player ? damage * PVP : damage)) {
                CombatHandler.orb(player, target);
            }
        }
        Vec3 line = end.subtract(eye);
        int points = (int) Math.min(24, line.length() * 1.5);
        for (int i = 2; i < points; i++) {
            Vec3 p = eye.add(line.scale((double) i / points));
            player.serverLevel().sendParticles(ParticleTypes.CRIT, p.x, p.y - 0.15, p.z, 1, 0, 0, 0, 0);
        }
    }

    static boolean isBarraging(Player player) {
        return !player.level().isClientSide && BARRAGES.containsKey(player.getUUID());
    }

    static void startBarrage(ServerPlayer player, PlayerDevilData data) {
        if (player.isPassenger() || isBarraging(player) || onCooldown(player, BARRAGE_TAG, 10)) {
            return;
        }
        if (data.getBlood() < 1) {
            message(player, "no_blood");
            return;
        }
        BARRAGES.put(player.getUUID(), new Barrage());
        ModNetwork.effect(player, EffectPacket.Type.BARRAGE_START, -1, Vec3.ZERO);
    }

    static void stopBarrage(Player player) {
        if (BARRAGES.remove(player.getUUID()) != null && player instanceof ServerPlayer serverPlayer) {
            startCooldown(serverPlayer, BARRAGE_TAG);
            ModNetwork.effect(serverPlayer, EffectPacket.Type.BARRAGE_STOP, -1, Vec3.ZERO);
        }
    }

    private static void barrage(ServerPlayer player, Barrage barrage) {
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || !data.isTransformedAs(HybridType.CROSSBOW) || player.isPassenger()) {
            stopBarrage(player);
            return;
        }
        barrage.drain += BARRAGE_DRAIN;
        int cost = (int) barrage.drain;
        if (cost > 0) {
            barrage.drain -= cost;
            TransformationHandler.spend(player, data, Math.min(cost, data.getBlood()));
            if (!data.isTransformed()) {
                stopBarrage(player);
                return;
            }
        }
        barrage.airTicks = player.onGround() ? 0 : barrage.airTicks + 1;
        AbilityHandler.protectFall(player);
        // Небольшой подскок в начале, затем зависание
        double lift = barrage.age < 4 ? 0.3 : barrage.airTicks > BARRAGE_MAX_AIR ? -0.1 : 0.0;
        player.setDeltaMovement(0, lift, 0);
        player.hurtMarked = true;

        if (barrage.age % 2 == 0) {
            for (int i = -1; i <= 1; i++) {
                float yaw = player.getYRot() + i * 16F + (player.getRandom().nextFloat() - 0.5F) * 14F;
                float pitch = player.getXRot() + (player.getRandom().nextFloat() - 0.5F) * 8F;
                FinisherHandler.during(player,
                        () -> bolt(player, Vec3.directionFromRotation(pitch, yaw), BARRAGE_RANGE, BARRAGE_DAMAGE));
            }
            sound(player, SoundEvents.CROSSBOW_SHOOT, 0.6F, 1.8F);
        }
        barrage.age++;
    }

    static void blitz(ServerPlayer player, PlayerDevilData data) {
        if (player.isPassenger() || onCooldown(player, BLITZ_TAG, BLITZ_COOLDOWN)) {
            return;
        }
        if (data.getBlood() < BLITZ_COST) {
            message(player, "no_blood");
            return;
        }
        stopBarrage(player);
        Set<LivingEntity> targets = dash(player, ParticleTypes.END_ROD);
        if (targets == null) {
            return; // впереди стена: кровь и КД не тратятся
        }
        startCooldown(player, BLITZ_TAG);
        BLITZES.put(player.getUUID(), new Blitz(new ArrayList<>(targets)));
        ModNetwork.effect(player, EffectPacket.Type.BLITZ, -1, Vec3.ZERO);
        sound(player, SoundEvents.TRIDENT_RIPTIDE_3, 1.0F, 1.6F);
        TransformationHandler.spend(player, data, BLITZ_COST);
    }

    /** Рывок на 12 блоков вперёд; возвращает задетых или null, если путь закрыт сразу. */
    static Set<LivingEntity> dash(ServerPlayer player, SimpleParticleType trail) {
        Vec3 step = Vec3.directionFromRotation(0F, player.getYRot()).scale(0.5);
        Vec3 start = player.position();
        Vec3 position = start;
        Set<LivingEntity> targets = new LinkedHashSet<>();
        List<Vec3> path = new ArrayList<>();
        path.add(start);
        for (int i = 0; i < BLITZ_DISTANCE * 2; i++) {
            Vec3 next = position.add(step);
            if (!fits(player, next)) {
                next = next.add(0, 1, 0); // ступенька в один блок
                if (!fits(player, next)) {
                    break;
                }
            }
            position = next;
            path.add(position);
            AABB box = player.getBoundingBox().move(position.subtract(start)).inflate(0.9, 0.4, 0.9);
            targets.addAll(player.level().getEntitiesOfClass(LivingEntity.class, box,
                    e -> CombatHandler.canTarget(player, e)));
            player.serverLevel().sendParticles(trail,
                    position.x, position.y + 1.0, position.z, 3, 0.15, 0.4, 0.15, 0.01);
        }
        if (position.equals(start)) {
            return null;
        }
        GLIDES.put(player.getUUID(), new Glide(path));
        AbilityHandler.protectFall(player);
        return targets;
    }

    /** Перемещает по пути рывка за несколько тиков, не трогая поворот камеры. */
    private static void glide(ServerPlayer player, Glide glide) {
        glide.tick++;
        Vec3 point = glide.path.get((glide.path.size() - 1) * glide.tick / GLIDE_TICKS);
        player.connection.teleport(point.x, point.y, point.z, player.getYRot(), player.getXRot(),
                EnumSet.of(RelativeMovement.X_ROT, RelativeMovement.Y_ROT));
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        AbilityHandler.protectFall(player);
        if (glide.tick >= GLIDE_TICKS) {
            GLIDES.remove(player.getUUID());
        }
    }

    private static boolean fits(ServerPlayer player, Vec3 position) {
        return player.level().noCollision(player, player.getBoundingBox().move(position.subtract(player.position())));
    }

    private static void slash(ServerPlayer player, Blitz blitz) {
        for (LivingEntity target : blitz.targets) {
            if (!target.isAlive() || target.level() != player.level()) {
                continue;
            }
            target.invulnerableTime = 0;
            target.hurt(player.damageSources().playerAttack(player),
                    target instanceof Player ? BLITZ_DAMAGE * PVP : BLITZ_DAMAGE);
            double y = target.getY(0.6);
            player.serverLevel().sendParticles(ParticleTypes.CRIT, target.getX(), y, target.getZ(), 20, 0.3, 0.4, 0.3, 0.3);
            player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), y, target.getZ(), 2, 0.3, 0.3, 0.3, 0);
            player.level().playSound(null, target.getX(), y, target.getZ(),
                    SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.8F);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            clear(player);
            return;
        }
        Glide moving = GLIDES.get(player.getUUID());
        if (moving != null) {
            glide(player, moving);
        }
        Barrage barrage = BARRAGES.get(player.getUUID());
        if (barrage != null) {
            barrage(player, barrage);
        }
        Blitz blitz = BLITZES.get(player.getUUID());
        if (blitz != null && --blitz.ticks <= 0) {
            BLITZES.remove(player.getUUID());
            FinisherHandler.during(player, () -> slash(player, blitz));
        }
    }

    /** В форме падение наносит на 80% меньше урона. */
    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && isCrossbow(player)) {
            event.setDamageMultiplier(event.getDamageMultiplier() * 0.2F);
        }
    }

    private static void clear(Player player) {
        stopBarrage(player);
        BLITZES.remove(player.getUUID());
        GLIDES.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        clear(event.getEntity());
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        clear(event.getEntity());
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer
                && isBarraging(target)) {
            ModNetwork.effectTo(target, viewer, EffectPacket.Type.BARRAGE_START, -1, Vec3.ZERO);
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

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
