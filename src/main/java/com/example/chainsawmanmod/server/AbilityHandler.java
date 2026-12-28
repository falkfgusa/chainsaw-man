package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Рывок-разрез и цепной захват. Всё считается на сервере. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AbilityHandler {
    private static final int DASH_COST = 20;
    private static final int DASH_TICKS = 8; // по 1 блоку за тик
    private static final int DASH_COOLDOWN = 20;
    private static final int GRAPPLE_COST = 15;
    private static final double GRAPPLE_RANGE = 20.0;
    private static final double PULL_SPEED = 1.2;
    private static final int PULL_TICKS = 30;
    private static final int GRAPPLE_COOLDOWN = 30;
    private static final int SAFE_FALL_TICKS = 60;

    private static final String DASH_TAG = ChainsawManMod.MOD_ID + "_dash";
    private static final String GRAPPLE_TAG = ChainsawManMod.MOD_ID + "_grapple";
    private static final String SAFE_FALL_TAG = ChainsawManMod.MOD_ID + "_safe_fall";

    private static final Map<UUID, Dash> DASHES = new HashMap<>();
    private static final Map<UUID, Pull> PULLS = new HashMap<>();

    private static final class Dash {
        final Vec3 direction;
        final Set<Integer> hit = new HashSet<>();
        int ticks = DASH_TICKS;

        Dash(Vec3 direction) {
            this.direction = direction;
        }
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

    static boolean isDashing(Player player) {
        return !player.level().isClientSide && DASHES.containsKey(player.getUUID());
    }

    static void dash(ServerPlayer player, PlayerDevilData data) {
        if (player.isPassenger() || onCooldown(player, DASH_TAG, DASH_COOLDOWN)) {
            return;
        }
        if (data.getBlood() < DASH_COST) {
            message(player, "no_blood");
            return;
        }
        Vec3 look = player.getLookAngle();
        Vec3 direction = new Vec3(look.x, Mth.clamp(look.y, -0.3, 0.4), look.z).normalize();
        PULLS.remove(player.getUUID());
        DASHES.put(player.getUUID(), new Dash(direction)); // до траты крови: рывок должен считаться атакой формы
        startCooldown(player, DASH_TAG);
        play(player, ModSounds.DASH.get(), 1.0F);
        play(player, ModSounds.ENGINE_REV.get(), 1.4F); // второй слой: мотор
        TransformationHandler.spend(player, data, DASH_COST);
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
        DASHES.remove(player.getUUID());
        PULLS.put(player.getUUID(), pull);
        startCooldown(player, GRAPPLE_TAG);
        chain(player, hook);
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
        Dash dash = DASHES.get(player.getUUID());
        if (dash != null) {
            tickDash(player, dash);
        }
        Pull pull = PULLS.get(player.getUUID());
        if (pull != null && !tickPull(player, pull)) {
            PULLS.remove(player.getUUID());
        }
    }

    private static void tickDash(ServerPlayer player, Dash dash) {
        protectFall(player);
        AABB area = player.getBoundingBox().expandTowards(dash.direction.scale(1.5)).inflate(0.8);
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                e -> CombatHandler.canTarget(player, e))) {
            if (player.hasLineOfSight(target) && dash.hit.add(target.getId())
                    && target.hurt(player.damageSources().playerAttack(player), damage)) {
                Vec3 motion = target.getDeltaMovement();
                target.setDeltaMovement(motion.x, 0.8, motion.z);
                target.hurtMarked = true;
            }
        }
        player.serverLevel().sendParticles(CombatHandler.BLOOD_DUST,
                player.getX(), player.getY() + 0.9, player.getZ(), 14, 0.25, 0.4, 0.25, 0);

        if (dash.ticks-- > 0) {
            move(player, dash.direction);
        } else {
            move(player, dash.direction.scale(0.2));
            DASHES.remove(player.getUUID());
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
            chain(player, target.getBoundingBox().getCenter());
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
        chain(player, pull.anchor);
        return true;
    }

    private static void move(Entity entity, Vec3 motion) {
        entity.setDeltaMovement(motion);
        entity.hurtMarked = true; // отправляет скорость клиентам
    }

    private static void chain(ServerPlayer player, Vec3 to) {
        Vec3 from = player.position().add(0, 1.1, 0);
        Vec3 step = to.subtract(from);
        int points = (int) (step.length() * 2);
        for (int i = 1; i <= points; i++) {
            Vec3 p = from.add(step.scale((double) i / points));
            player.serverLevel().sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }

    private static void protectFall(ServerPlayer player) {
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
        DASHES.remove(player.getUUID());
        PULLS.remove(player.getUUID());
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
