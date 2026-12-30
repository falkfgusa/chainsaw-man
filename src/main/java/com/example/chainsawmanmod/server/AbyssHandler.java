package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.registry.ModSounds;
import com.example.chainsawmanmod.world.AbyssTravel;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Правила Бездны: спасительный рёв пилы и выброс в Обычный мир вместо смерти. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AbyssHandler {
    private static final float LOW_HEALTH = 5.0F;
    private static final float SAVED_HEALTH = 4.0F;
    private static final int RESCUE_COOLDOWN = 600;
    private static final int RESCUE_TICKS = 80;
    private static final String RESCUE_TAG = ChainsawManMod.MOD_ID + "_abyss_rescue";
    /** Телепорт откладывается до конца тика: внутри обработки урона менять мир нельзя. */
    private static final Set<UUID> EJECT = new HashSet<>();

    private AbyssHandler() {}

    // LivingDamageEvent: урон уже посчитан с учётом брони и резиста
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().dimension() != AbyssTravel.ABYSS) {
            return;
        }
        float after = player.getHealth() - event.getAmount();
        if (after > LOW_HEALTH || after <= 0F) return;
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(RESCUE_TAG);
        if (last > 0 && now >= last && now - last < RESCUE_COOLDOWN) return;
        player.getPersistentData().putLong(RESCUE_TAG, now);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.ENGINE_REV.get(), SoundSource.PLAYERS, 3.0F, 0.6F);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, RESCUE_TICKS, 1));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, RESCUE_TICKS, 0));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void death(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().dimension() != AbyssTravel.ABYSS
                || event.getSource().is(DamageTypes.GENERIC_KILL)) {
            return;
        }
        event.setCanceled(true);
        player.setHealth(SAVED_HEALTH);
        player.invulnerableTime = 60;
        player.getActiveEffects().stream().map(MobEffectInstance::getEffect)
                .filter(effect -> effect.getCategory() == MobEffectCategory.HARMFUL)
                .toList().forEach(player::removeEffect);
        player.clearFire();
        player.setTicksFrozen(0);
        player.setAirSupply(player.getMaxAirSupply());
        player.fallDistance = 0F;
        EJECT.add(player.getUUID());
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || EJECT.isEmpty()) return;
        for (UUID id : EJECT) {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(id);
            if (player != null) AbyssTravel.toSpawn(player);
        }
        EJECT.clear();
    }
}
