package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.BloodRules;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.entity.BloodOrbEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Добивание моба приёмом V или G: эффект и двойная порция крови. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FinisherHandler {
    private static ServerPlayer attacker;

    private FinisherHandler() {
    }

    /** Всё, что умрёт внутри action, считается добитым спецприёмом. */
    static void during(ServerPlayer player, Runnable action) {
        ServerPlayer previous = attacker;
        attacker = player;
        try {
            action.run();
        } finally {
            attacker = previous;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        ServerPlayer player = attacker;
        if (player == null || !(event.getEntity() instanceof Mob victim)
                || !(victim.level() instanceof ServerLevel level)) {
            return;
        }
        HybridType type = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.getHybridType()).orElse(HybridType.NONE);
        double x = victim.getX(), y = victim.getY(0.6), z = victim.getZ();
        switch (type) {
            case CHAINSAW -> {
                for (int i = 0; i < 8; i++) {
                    level.sendParticles(CombatHandler.BLOOD_DUST, x, y + i * 0.3, z, 14, 0.1 + i * 0.07, 0.15, 0.1 + i * 0.07, 0);
                }
            }
            case BOMB -> {
                level.sendParticles(ParticleTypes.LAVA, x, y, z, 20, 0.3, 0.3, 0.3, 0);
                level.sendParticles(ParticleTypes.FIREWORK, x, y, z, 50, 0.2, 0.2, 0.2, 0.25);
            }
            default -> {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 10, 0.8, 0.8, 0.8, 0);
                level.sendParticles(ParticleTypes.CLOUD, x, y, z, 30, 0.2, 0.2, 0.2, 0.3);
            }
        }
        level.playSound(null, x, y, z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.2F, 0.5F);
        // Обычная смерть уже даёт две сферы, добивание добавляет ещё две
        if (BloodRules.usesBlood(player) && !CombatHandler.bloodless(victim)) {
            BloodOrbEntity.spawn(victim, player);
            BloodOrbEntity.spawn(victim, player);
        }
    }
}
