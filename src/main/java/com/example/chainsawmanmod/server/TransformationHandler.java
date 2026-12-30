package com.example.chainsawmanmod.server;


import com.example.chainsawmanmod.capability.HybridType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;

import com.example.chainsawmanmod.advancement.ModAdvancements;
import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TransformationHandler {
    private static final UUID SPEED_ID = UUID.fromString("6f1c2a40-3b1e-4c59-9d0a-1a7b5e2f9c01");
    private static final UUID DAMAGE_ID = UUID.fromString("6f1c2a40-3b1e-4c59-9d0a-1a7b5e2f9c02");
    private static final UUID KNOCKBACK_ID = UUID.fromString("6f1c2a40-3b1e-4c59-9d0a-1a7b5e2f9c03");

    private static final UUID STEP_ID = UUID.fromString("6f1c2a40-3b1e-4c59-9d0a-1a7b5e2f9c05");

    private static final String TOGGLE_TAG = ChainsawManMod.MOD_ID + "_toggle";
    private static final int TOGGLE_COOLDOWN = 20;
    private static final int DRAIN_INTERVAL = 10; // 1 крови за 10 тиков = 2 в секунду
    private static final int EXHAUSTION_TICKS = 300;
    private static final DustParticleOptions BLOOD_DUST =
            new DustParticleOptions(new Vector3f(0.55F, 0.0F, 0.02F), 1.1F);

    private TransformationHandler() {
    }

    public static void toggle(ServerPlayer player, PlayerDevilData data) {
        if (!data.isHybrid()) {
            message(player, "not_hybrid");
            return;
        }
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(TOGGLE_TAG);
        if (now >= last && now - last < TOGGLE_COOLDOWN) {
            return;
        }
        if (!data.getHybridType().hasForm()) {
            message(player, "form_unavailable");
            return;
        }
        if (!data.isTransformed() && data.getBlood() == 0) {
            message(player, "no_blood");
            return;
        }
        player.getPersistentData().putLong(TOGGLE_TAG, now);

        boolean transform = !data.isTransformed();
        if (transform) {
            // Урон символический и не должен убивать
            if (player.getHealth() > 2.0F) {
                player.hurt(player.damageSources().generic(), 2.0F);
            }
            if (data.getHybridType() == HybridType.BOMB) {
                // Только частицы и звук: ни урона, ни разрушений
                player.serverLevel().sendParticles(ParticleTypes.EXPLOSION,
                        player.getX(), player.getY() + 1.2, player.getZ(), 6, 0.6, 0.6, 0.6, 0);
                player.serverLevel().sendParticles(ParticleTypes.FLAME,
                        player.getX(), player.getY() + 1.2, player.getZ(), 50, 0.3, 0.6, 0.3, 0.1);
                play(player, SoundEvents.GENERIC_EXPLODE, 1.0F, 1.0F);
            } else if (data.getHybridType() == HybridType.CROSSBOW) {
                play(player, SoundEvents.CROSSBOW_LOADING_END, 1.2F, 0.6F);
                play(player, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.8F, 1.6F);
                player.serverLevel().sendParticles(ParticleTypes.CRIT,
                        player.getX(), player.getY() + 1.2, player.getZ(), 40, 0.4, 0.6, 0.4, 0.2);
            } else if (data.getHybridType() == HybridType.KATANA) {
                play(player, SoundEvents.ARMOR_EQUIP_NETHERITE, 1.2F, 0.7F);
                play(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
                player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK,
                        player.getX(), player.getY() + 1.2, player.getZ(), 6, 0.6, 0.6, 0.6, 0);
            } else if (data.getHybridType() == HybridType.WAR) {
                play(player, SoundEvents.ARMOR_EQUIP_NETHERITE, 1.2F, 0.5F);
                player.serverLevel().sendParticles(CombatHandler.BLOOD_DUST,
                        player.getX(), player.getY() + 1.2, player.getZ(), 80, 0.5, 0.8, 0.5, 0);
            } else if (data.getHybridType() == HybridType.BLOOD) {
                play(player, SoundEvents.HONEY_BLOCK_BREAK, 1.2F, 0.6F);
                play(player, SoundEvents.WARDEN_HEARTBEAT, 1.5F, 1.0F);
                player.serverLevel().sendParticles(CombatHandler.BLOOD_DUST,
                        player.getX(), player.getY() + 1.2, player.getZ(), 90, 0.4, 0.8, 0.4, 0);
            } else {
                play(player, ModSounds.STARTER_PULL.get(), 1.0F, 0.8F);
                particles(player, 40);
            }
        }
        data.setTransformed(transform);
        if (data.isTransformed()) {
            ModAdvancements.award(player, ModAdvancements.BLOOD_THIRST);
        }
        updateModifiers(player, transform);
        ModNetwork.sync(player);
        message(player, !transform ? "reverted"
                : data.getHybridType() == HybridType.BOMB ? "transformed_bomb"
                : data.getHybridType() == HybridType.CROSSBOW ? "transformed_crossbow"
                : data.getHybridType() == HybridType.KATANA ? "transformed_katana"
                : data.getHybridType() == HybridType.WAR ? "transformed_war"
                : data.getHybridType() == HybridType.BLOOD ? "transformed_blood" : "transformed");
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator()) {
            return;
        }
        player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            updateModifiers(player, data.isTransformed());
            // Авто-шаг на целый блок только на спринте в форме
            update(player, ForgeMod.STEP_HEIGHT_ADDITION.get(), STEP_ID, 0.6, AttributeModifier.Operation.ADDITION,
                    data.isTransformed() && (player.isSprinting() || AbilityHandler.isSpinning(player)));
            if (data.isTransformed()) {
                tickForm(player, data);
            }
        });
    }

    /** Трата крови на приём: если кровь кончилась, наступает то же истощение. */
    static void spend(ServerPlayer player, PlayerDevilData data, int amount) {
        boolean wasTransformed = data.isTransformed();
        if (!data.consumeBlood(amount)) {
            return;
        }
        if (wasTransformed && !data.isTransformed()) {
            exhaust(player);
            updateModifiers(player, false);
        }
        ModNetwork.sync(player);
    }

    private static void tickForm(ServerPlayer player, PlayerDevilData data) {
        MobEffectInstance jump = player.getEffect(MobEffects.JUMP);
        if (jump == null || jump.getDuration() <= 10) {
            // Прыгучесть II позволяет запрыгнуть на 2 блока
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 30, 1, false, false, false));
        }

        if (data.getHybridType() == HybridType.CHAINSAW) {
            long sinceToggle = player.level().getGameTime() - player.getPersistentData().getLong(TOGGLE_TAG);
            if (sinceToggle == 8) {
                play(player, ModSounds.ENGINE_REV.get(), 1.0F, 0.6F);
            }
            if (player.tickCount % 25 == 0) {
                play(player, ModSounds.ENGINE_IDLE.get(), 0.25F, 0.5F);
            }
            if (player.tickCount % 6 == 0) {
                particles(player, 3);
            }
        }
        if (player.tickCount % DRAIN_INTERVAL == 0) {
            data.setBlood(data.getBlood() - 1); // при нуле форма отключается сама
            if (!data.isTransformed()) {
                exhaust(player);
                updateModifiers(player, false);
            }
            ModNetwork.sync(player);
        }
    }

    private static void exhaust(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, EXHAUSTION_TICKS, 1));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, EXHAUSTION_TICKS, 1));
        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, EXHAUSTION_TICKS, 0));
        message(player, "exhausted");
    }

    private static void updateModifiers(ServerPlayer player, boolean active) {
        boolean crossbow = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.getHybridType() == HybridType.CROSSBOW).orElse(false);
        update(player, Attributes.MOVEMENT_SPEED, SPEED_ID, crossbow ? 0.5 : 0.4,
                AttributeModifier.Operation.MULTIPLY_TOTAL, active);
        update(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID, 6.0, AttributeModifier.Operation.ADDITION, active);
        update(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, 0.6, AttributeModifier.Operation.ADDITION, active);
    }

    private static void update(ServerPlayer player, Attribute attribute, UUID id, double amount,
                               AttributeModifier.Operation operation, boolean active) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        boolean present = instance.getModifier(id) != null;
        if (active && !present) {
            instance.addTransientModifier(new AttributeModifier(id, "Devil form", amount, operation));
        } else if (!active && present) {
            instance.removeModifier(id);
        }
    }

    private static void play(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void particles(ServerPlayer player, int count) {
        player.serverLevel().sendParticles(BLOOD_DUST,
                player.getX(), player.getY() + 1.1, player.getZ(), count, 0.3, 0.5, 0.3, 0.0);
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
