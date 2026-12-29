package com.example.chainsawmanmod.server;

import net.minecraft.core.particles.ParticleTypes;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.EffectPacket;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Вихрь (удержание V) и цепной захват. Всё считается на сервере. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AbilityHandler {
    private static final double VORTEX_SPEED = 0.7;           // блоков за тик
    private static final float VORTEX_DRAIN = 0.6F;           // 12 крови в секунду
    private static final double VORTEX_RADIUS = 3.0;
    private static final int VORTEX_HIT_INTERVAL = 4;
    private static final float VORTEX_DAMAGE = 0.5F;          // доля урона атаки за удар
    private static final float VORTEX_PVP = 0.6F;
    private static final int VORTEX_MAX_TICKS = 100;
    private static final int VORTEX_COOLDOWN = 60;
    private static final int GRAPPLE_COST = 15;
    private static final double GRAPPLE_RANGE = 20.0;
    private static final double PULL_SPEED = 1.2;
    private static final int PULL_TICKS = 30;
    private static final int GRAPPLE_COOLDOWN = 30;
    private static final float CHAIN_DAMAGE = 4.0F;
    private static final float CHAIN_PVP_DAMAGE = 3.0F;
    private static final int SAFE_FALL_TICKS = 60;

    private static final String VORTEX_TAG = ChainsawManMod.MOD_ID + "_vortex";
    private static final String GRAPPLE_TAG = ChainsawManMod.MOD_ID + "_grapple";
    private static final String SAFE_FALL_TAG = ChainsawManMod.MOD_ID + "_safe_fall";

    private static final Map<UUID, Vortex> VORTEXES = new HashMap<>();
    private static final Map<UUID, Pull> PULLS = new HashMap<>();

    private static final class Vortex {
        int age;
        double fall;
        float drain = 1F; // запуск стоит 1 крови, чтобы частые нажатия не были бесплатными
    }

    private static final class Pull {
        /** null: игрока тянет к точке anchor. Иначе цель тянет к игроку. */
        @Nullable
        final LivingEntity target;
        final Vec3 anchor;
        int ticks = PULL_TICKS;
        Vec3 lastPosition;
        int stuck;

        Pull(@Nullable LivingEntity target, Vec3 anchor) {
            this.target = target;
            this.anchor = anchor;
        }
    }

    private AbilityHandler() {
    }

    static boolean isSpinning(Player player) {
        return !player.level().isClientSide && VORTEXES.containsKey(player.getUUID());
    }

    static void startVortex(ServerPlayer player, PlayerDevilData data) {
        if (player.isPassenger() || isSpinning(player) || onCooldown(player, VORTEX_TAG, VORTEX_COOLDOWN)) {
            return;
        }
        if (data.getBlood() < 1) {
            message(player, "no_blood");
            return;
        }
        stopPull(player);
        VORTEXES.put(player.getUUID(), new Vortex());
        ModNetwork.effect(player, EffectPacket.Type.VORTEX_START, -1, Vec3.ZERO);
        play(player, ModSounds.DASH.get(), 1.0F);
        play(player, ModSounds.ENGINE_REV.get(), 1.4F);
    }

    static void stopVortex(Player player) {
        if (VORTEXES.remove(player.getUUID()) != null && player instanceof ServerPlayer serverPlayer) {
            startCooldown(serverPlayer, VORTEX_TAG);
            Vec3 motion = serverPlayer.getDeltaMovement();
            move(serverPlayer, new Vec3(motion.x * 0.2, Math.min(motion.y, 0), motion.z * 0.2));
            ModNetwork.effect(serverPlayer, EffectPacket.Type.VORTEX_STOP, -1, Vec3.ZERO);
        }
    }

    private static void tickVortex(ServerPlayer player, Vortex vortex) {
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || !data.isTransformed() || player.isPassenger()) {
            stopVortex(player);
            return;
        }
        vortex.drain += VORTEX_DRAIN;
        int cost = (int) vortex.drain;
        if (cost > 0) {
            vortex.drain -= cost;
            TransformationHandler.spend(player, data, Math.min(cost, data.getBlood()));
            if (!data.isTransformed()) {
                stopVortex(player); // кровь кончилась
                return;
            }
        }

        if (vortex.age >= VORTEX_MAX_TICKS) {
            stopVortex(player);
            return;
        }
        // Строго горизонтально; вертикаль только вниз (гравитация считается здесь)
        Vec3 forward = Vec3.directionFromRotation(0F, player.getYRot());
        vortex.fall = player.onGround() ? 0 : (vortex.fall - 0.08) * 0.98;
        move(player, new Vec3(forward.x * VORTEX_SPEED, player.onGround() ? -0.08 : vortex.fall,
                forward.z * VORTEX_SPEED));

        if (vortex.age % VORTEX_HIT_INTERVAL == 0) {
            FinisherHandler.during(player, () -> slice(player));
        }
        double angle = vortex.age * 1.1;
        for (int i = 0; i < 3; i++) {
            double a = angle + i * Math.PI * 2 / 3;
            player.serverLevel().sendParticles(CombatHandler.BLOOD_DUST,
                    player.getX() + Math.cos(a) * 1.6, player.getY() + 0.4 + i * 0.5,
                    player.getZ() + Math.sin(a) * 1.6, 3, 0.15, 0.15, 0.15, 0);
        }
        if (vortex.age % 10 == 9) {
            play(player, ModSounds.ENGINE_REV.get(), 1.6F);
        }
        vortex.age++;
    }

    private static void slice(ServerPlayer player) {
        float base = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * VORTEX_DAMAGE;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(VORTEX_RADIUS, 1.5, VORTEX_RADIUS),
                e -> CombatHandler.canTarget(player, e))) {
            if (player.distanceTo(target) > VORTEX_RADIUS + target.getBbWidth() * 0.5
                    || !player.hasLineOfSight(target)) {
                continue;
            }
            target.invulnerableTime = 0; // иначе удар проходил бы только раз в полсекунды
            float damage = target instanceof Player ? base * VORTEX_PVP : base;
            if (target.hurt(player.damageSources().playerAttack(player), damage)) {
                Vec3 motion = target.getDeltaMovement();
                move(target, new Vec3(motion.x, 0.45, motion.z));
            }
        }
        player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,
                player.getX(), player.getY() + 1.0, player.getZ(), 4, 1.2, 0.3, 1.2, 0);
        play(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F);
    }

    static void grapple(ServerPlayer player, PlayerDevilData data) {
        if (player.isPassenger() || onCooldown(player, GRAPPLE_TAG, GRAPPLE_COOLDOWN)) {
            return;
        }
        if (data.getBlood() < GRAPPLE_COST) {
            message(player, "no_blood");
            return;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(GRAPPLE_RANGE));
        BlockHitResult block = player.level().clip(new ClipContext(eye, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 limit = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(player.level(), player, eye, limit,
                new AABB(eye, limit).inflate(1.0),
                e -> e instanceof LivingEntity living && CombatHandler.canTarget(player, living)
                        && !living.getType().is(Tags.EntityTypes.BOSSES));

        Pull pull;
        Vec3 hook;
        if (entity != null) {
            LivingEntity target = (LivingEntity) entity.getEntity();
            float damage = target instanceof Player ? CHAIN_PVP_DAMAGE : CHAIN_DAMAGE;
            boolean[] result = new boolean[1];
            FinisherHandler.during(player,
                    () -> result[0] = target.hurt(player.damageSources().playerAttack(player), damage));
            boolean wounded = result[0];
            if (target instanceof Player && !wounded) {
                // Игрок уклонился или неуязвим: цепь сорвалась, но выстрел потрачен
                startCooldown(player, GRAPPLE_TAG);
                play(player, ModSounds.CHAIN_SHOT.get(), 1.0F);
                message(player, "chain_dodged");
                TransformationHandler.spend(player, data, GRAPPLE_COST);
                return;
            }
            target.stopRiding();
            hook = target.getBoundingBox().getCenter();
            pull = new Pull(target, hook);
        } else if (block.getType() != HitResult.Type.MISS) {
            hook = block.getLocation();
            pull = new Pull(null, hook);
        } else {
            message(player, "no_target"); // промах бесплатный
            return;
        }
        stopVortex(player);
        PULLS.put(player.getUUID(), pull);
        startCooldown(player, GRAPPLE_TAG);
        ModNetwork.effect(player, EffectPacket.Type.CHAIN_START,
                pull.target == null ? -1 : pull.target.getId(), hook);
        play(player, ModSounds.CHAIN_SHOT.get(), 1.0F);
        play(player, SoundEvents.CHAIN_BREAK, 0.7F);
        TransformationHandler.spend(player, data, GRAPPLE_COST);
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
        Vortex vortex = VORTEXES.get(player.getUUID());
        if (vortex != null) {
            tickVortex(player, vortex);
        }
        Pull pull = PULLS.get(player.getUUID());
        if (pull != null && !tickPull(player, pull)) {
            stopPull(player);
        }
    }

    /** @return false, когда притягивание закончено */
    private static boolean tickPull(ServerPlayer player, Pull pull) {
        if (pull.target != null) {
            LivingEntity target = pull.target;
            if (!target.isAlive() || target.level() != player.level()) {
                return false;
            }
            Vec3 to = player.position().subtract(target.position());
            if (to.length() < 2.5 || pull.ticks-- <= 0) {
                move(target, Vec3.ZERO);
                return false;
            }
            move(target, to.normalize().scale(Math.min(PULL_SPEED, to.length() * 0.4)).add(0, 0.1, 0));
            target.fallDistance = 0;
            return true;
        }

        protectFall(player);
        Vec3 to = pull.anchor.subtract(player.position().add(0, 1, 0));
        boolean still = pull.lastPosition != null && pull.lastPosition.distanceToSqr(player.position()) < 0.01;
        pull.stuck = still ? pull.stuck + 1 : 0;
        pull.lastPosition = player.position();
        if (to.length() < 1.5 || pull.ticks-- <= 0 || pull.stuck >= 6 || player.isShiftKeyDown()) {
            move(player, new Vec3(0, 0.45, 0)); // подскок, чтобы перелезть через край
            return false;
        }
        move(player, to.normalize().scale(PULL_SPEED));
        return true;
    }

    private static void move(Entity entity, Vec3 motion) {
        entity.setDeltaMovement(motion);
        entity.hurtMarked = true; // отправляет скорость клиентам
    }

    private static void stopPull(Player player) {
        if (PULLS.remove(player.getUUID()) != null && player instanceof ServerPlayer serverPlayer) {
            ModNetwork.effect(serverPlayer, EffectPacket.Type.CHAIN_STOP, -1, Vec3.ZERO);
        }
    }

    static void protectFall(ServerPlayer player) {
        player.fallDistance = 0;
        player.getPersistentData().putLong(SAFE_FALL_TAG, player.level().getGameTime() + SAFE_FALL_TICKS);
    }

    /** Одно безопасное приземление после рывка или крюка. */
    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            long left = player.getPersistentData().getLong(SAFE_FALL_TAG) - player.level().getGameTime();
            if (left > 0 && left <= SAFE_FALL_TICKS) {
                player.getPersistentData().remove(SAFE_FALL_TAG);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        clear(event.getEntity());
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        clear(event.getEntity());
    }

    private static void clear(Player player) {
        stopVortex(player);
        stopPull(player);
    }

    /** Вошедший в зону видимости получает уже идущие вихрь и цепь. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (!(event.getTarget() instanceof ServerPlayer target)
                || !(event.getEntity() instanceof ServerPlayer viewer)) {
            return;
        }
        if (isSpinning(target)) {
            ModNetwork.effectTo(target, viewer, EffectPacket.Type.VORTEX_START, -1, Vec3.ZERO);
        }
        Pull pull = PULLS.get(target.getUUID());
        if (pull != null) {
            ModNetwork.effectTo(target, viewer, EffectPacket.Type.CHAIN_START,
                    pull.target == null ? -1 : pull.target.getId(), pull.anchor);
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

    private static void play(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, pitch);
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
