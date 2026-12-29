package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.EffectPacket;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEffects;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Гибрид Катаны: стойка иайдо и круговой взмах. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KatanaHandler {
    private static final int STANCE_MAX = 40;        // 2 секунды
    private static final int IAIDO_COST = 20;
    private static final int IAIDO_DELAY = 6;        // разрез в конце выпада
    private static final float IAIDO_DAMAGE = 12.0F; // +8 при полной зарядке
    private static final int SPIN_COST = 15;
    private static final int SPIN_COOLDOWN = 60;
    private static final double SPIN_RADIUS = 3.5;
    private static final float SPIN_DAMAGE = 8.0F;
    private static final float PVP = 0.65F;

    private static final String IAIDO_TAG = ChainsawManMod.MOD_ID + "_iaido";
    private static final String SPIN_TAG = ChainsawManMod.MOD_ID + "_katana_spin";

    private static final Map<UUID, Integer> STANCES = new HashMap<>();
    private static final Map<UUID, Cut> CUTS = new HashMap<>();

    private static final class Cut {
        final List<LivingEntity> targets;
        final float damage;
        int ticks = IAIDO_DELAY;

        Cut(List<LivingEntity> targets, float damage) {
            this.targets = targets;
            this.damage = damage;
        }
    }

    private KatanaHandler() {
    }

    static void startStance(ServerPlayer player, PlayerDevilData data) {
        if (player.isPassenger() || STANCES.containsKey(player.getUUID()) || onCooldown(player, IAIDO_TAG, 20)) {
            return;
        }
        if (data.getBlood() < IAIDO_COST) {
            message(player, "no_blood");
            return;
        }
        STANCES.put(player.getUUID(), 0);
        ModNetwork.effect(player, EffectPacket.Type.STANCE_START, -1, Vec3.ZERO);
        sound(player, SoundEvents.ARMOR_EQUIP_IRON, 0.6F);
    }

    /** Отпускание V: рывок и отложенный разрез. */
    static void release(ServerPlayer player) {
        Integer charge = STANCES.get(player.getUUID());
        if (charge == null) {
            return;
        }
        cancel(player);
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || !data.isTransformedAs(HybridType.KATANA) || data.getBlood() < IAIDO_COST
                || player.isPassenger()) {
            return;
        }
        Set<LivingEntity> targets = CrossbowHandler.dash(player, ParticleTypes.END_ROD);
        if (targets == null) {
            return;
        }
        float damage = IAIDO_DAMAGE + 8.0F * charge / STANCE_MAX;
        CUTS.put(player.getUUID(), new Cut(new ArrayList<>(targets), damage));
        ModNetwork.effect(player, EffectPacket.Type.IAIDO, -1, Vec3.ZERO);
        sound(player, SoundEvents.TRIDENT_RIPTIDE_1, 1.8F);
        TransformationHandler.spend(player, data, IAIDO_COST);
    }

    static void cancel(Player player) {
        if (STANCES.remove(player.getUUID()) != null && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getPersistentData().putLong(IAIDO_TAG, serverPlayer.level().getGameTime());
            ModNetwork.effect(serverPlayer, EffectPacket.Type.STANCE_STOP, -1, Vec3.ZERO);
        }
    }

    static void spin(ServerPlayer player, PlayerDevilData data) {
        int slot = readySlot(player);
        if (slot < 0) {
            return;
        }
        if (data.getBlood() < SPIN_COST) {
            message(player, "no_blood");
            return;
        }
        cancel(player);
        player.getPersistentData().putLong(SPIN_TAG + slot, player.level().getGameTime());
        FinisherHandler.during(player, () -> {
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(SPIN_RADIUS, 1.0, SPIN_RADIUS),
                    e -> CombatHandler.canTarget(player, e))) {
                if (player.distanceTo(target) > SPIN_RADIUS + target.getBbWidth() * 0.5 || !player.hasLineOfSight(target)) {
                    continue;
                }
                target.invulnerableTime = 0;
                if (target.hurt(player.damageSources().playerAttack(player),
                        target instanceof Player ? SPIN_DAMAGE * PVP : SPIN_DAMAGE)) {
                    target.addEffect(new MobEffectInstance(ModEffects.BLEEDING.get(), 100, 0));
                    target.knockback(1.2, player.getX() - target.getX(), player.getZ() - target.getZ());
                    target.hurtMarked = true;
                }
            }
        });
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + Math.cos(a) * 2.2,
                    player.getY() + 1.0, player.getZ() + Math.sin(a) * 2.2, 1, 0, 0, 0, 0);
        }
        ModNetwork.effect(player, EffectPacket.Type.SPIN, -1, Vec3.ZERO);
        sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F);
        TransformationHandler.spend(player, data, SPIN_COST);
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
        Integer charge = STANCES.get(player.getUUID());
        if (charge != null) {
            boolean active = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                    .map(d -> d.isTransformedAs(HybridType.KATANA)).orElse(false);
            if (!active) {
                cancel(player);
            } else if (charge >= STANCE_MAX) {
                release(player);
            } else {
                STANCES.put(player.getUUID(), charge + 1);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 3, true, false));
                player.serverLevel().sendParticles(ParticleTypes.SQUID_INK,
                        player.getX(), player.getY() + 0.8, player.getZ(), 1, 0.5, 0.5, 0.5, 0.01);
                player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                        player.getX(), player.getY() + 1.0, player.getZ(), 1, 0.5, 0.6, 0.5, 0.01);
            }
        }
        Cut cut = CUTS.get(player.getUUID());
        if (cut != null && --cut.ticks <= 0) {
            CUTS.remove(player.getUUID());
            // Дуга финального разреза перед игроком
            for (int i = -4; i <= 4; i++) {
                Vec3 point = player.position().add(Vec3.directionFromRotation(0F, player.getYRot() + i * 20F).scale(2.0));
                player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,
                        point.x, point.y + 1.1 + i * 0.08, point.z, 1, 0, 0, 0, 0);
            }
            FinisherHandler.during(player, () -> {
                for (LivingEntity target : cut.targets) {
                    if (!target.isAlive() || target.level() != player.level()) {
                        continue;
                    }
                    target.invulnerableTime = 0;
                    target.hurt(player.damageSources().playerAttack(player),
                            target instanceof Player ? cut.damage * PVP : cut.damage);
                    double y = target.getY(0.6);
                    player.serverLevel().sendParticles(ParticleTypes.CRIT,
                            target.getX(), y, target.getZ(), 24, 0.3, 0.4, 0.3, 0.3);
                    player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,
                            target.getX(), y, target.getZ(), 2, 0.3, 0.3, 0.3, 0);
                    player.level().playSound(null, target.getX(), y, target.getZ(),
                            SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.7F);
                }
            });
        }
    }

    private static void clear(Player player) {
        cancel(player);
        CUTS.remove(player.getUUID());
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
                && STANCES.containsKey(target.getUUID())) {
            ModNetwork.effectTo(target, viewer, EffectPacket.Type.STANCE_START, -1, Vec3.ZERO);
        }
    }

    /** Тики до восстановления заряда; 0, если заряд готов. */
    private static int chargeLeft(ServerPlayer player, int slot) {
        long last = player.getPersistentData().getLong(SPIN_TAG + slot);
        long passed = player.level().getGameTime() - last;
        return last > 0 && passed >= 0 && passed < SPIN_COOLDOWN ? (int) (SPIN_COOLDOWN - passed) : 0;
    }

    private static int readySlot(ServerPlayer player) {
        return chargeLeft(player, 0) == 0 ? 0 : chargeLeft(player, 1) == 0 ? 1 : -1;
    }

    static int charges(ServerPlayer player) {
        return (chargeLeft(player, 0) == 0 ? 1 : 0) + (chargeLeft(player, 1) == 0 ? 1 : 0);
    }

    static int nextCharge(ServerPlayer player) {
        int a = chargeLeft(player, 0);
        int b = chargeLeft(player, 1);
        return a == 0 ? b : b == 0 ? a : Math.min(a, b);
    }

    private static boolean onCooldown(ServerPlayer player, String tag, int ticks) {
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(tag);
        return now >= last && now - last < ticks;
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, pitch);
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
