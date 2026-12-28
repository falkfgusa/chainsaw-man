package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.advancement.ModAdvancements;
import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.entity.DevilPetEntity;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModSounds;
import java.util.ArrayList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Слияние с питомцем: спасает от смерти и делает гибридом. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FusionHandler {
    private static final double RADIUS = 16.0;

    private FusionHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void death(LivingDeathEvent event) {
        // Бездну и /kill не отменяем
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        for (DevilPetEntity pet : player.level().getEntitiesOfClass(DevilPetEntity.class,
                player.getBoundingBox().inflate(RADIUS),
                p -> p.isAlive() && p.isTame() && p.isOwnedBy(player))) {
            if (tryFuse(player, pet)) {
                event.setCanceled(true);
                return;
            }
        }
    }

    /** Уже ставший гибридом игрок питомца не расходует. */
    public static boolean tryFuse(ServerPlayer player, DevilPetEntity pet) {
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || data.isHybrid() || !pet.isAlive()) {
            return false;
        }
        data.setHybrid(true);
        data.setBlood(PlayerDevilData.MAX_BLOOD);
        ModNetwork.sync(player);

        player.setHealth(player.getMaxHealth());
        player.clearFire();
        for (MobEffectInstance effect : new ArrayList<>(player.getActiveEffects())) {
            if (effect.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                player.removeEffect(effect.getEffect());
            }
        }
        // Короткая защита, чтобы не умереть тут же снова
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0));

        double x = player.getX();
        double y = player.getY() + 1.0;
        double z = player.getZ();
        player.serverLevel().sendParticles(ParticleTypes.FLASH, x, y, z, 2, 0, 0, 0, 0);
        player.serverLevel().sendParticles(ParticleTypes.END_ROD, x, y, z, 80, 0.3, 0.6, 0.3, 0.2);
        player.serverLevel().sendParticles(CombatHandler.BLOOD_DUST, x, y, z, 80, 0.6, 0.8, 0.6, 0);
        player.serverLevel().sendParticles(ParticleTypes.HEART,
                pet.getX(), pet.getY() + 0.5, pet.getZ(), 5, 0.3, 0.3, 0.3, 0);
        player.level().playSound(null, x, y, z, ModSounds.HEARTBEAT.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
        player.level().playSound(null, x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 0.6F);
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + ".fused"), false);
        ModAdvancements.award(player, ModAdvancements.DEVIL_HEART);
        pet.discard();
        return true;
    }
}
