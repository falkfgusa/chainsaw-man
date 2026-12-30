package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.ModConfigs;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.registry.ModItems;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Первоклассный Охотник: пассивы, шквал клинков и боевая концентрация. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HunterContractHandler {
    private static final int BARRAGE_TICKS = 30;
    private static final int BARRAGE_INTERVAL = 3;
    private static final double BARRAGE_RANGE = 3.5;
    private static final double BARRAGE_CONE_COS = 0.6;
    /** Сколько тиков шквала уже прошло. */
    private static final Map<UUID, Integer> BARRAGE = new HashMap<>();

    // UUID совпадают с прежними модификаторами эффекта, чтобы убрать их из старых сохранений
    private static final UUID SPEED_ID = modifierId("master_speed");
    private static final UUID ATTACK_SPEED_ID = modifierId("master_attack_speed");
    private static final UUID DAMAGE_ID = modifierId("master_damage");

    private HunterContractHandler() {}

    private static UUID modifierId(String key) {
        return UUID.nameUUIDFromBytes((ChainsawManMod.MOD_ID + ":" + key).getBytes(StandardCharsets.UTF_8));
    }

    static void use(ServerPlayer player, PlayerDevilData data, int slot) {
        if (slot == 0) {
            if (data.cooldownTicks(DevilContract.MASTER_HUNTER) > 0) {
                message(player, "contract_cooldown");
                return;
            }
            data.startCooldown(DevilContract.MASTER_HUNTER);
            BARRAGE.put(player.getUUID(), 0);
        } else {
            data.setHunterStanceActive(!data.isHunterStanceActive());
            message(player, data.isHunterStanceActive() ? "hunter_stance_on" : "hunter_stance_off");
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 1.0F,
                    data.isHunterStanceActive() ? 1.3F : 0.7F);
        }
        ModNetwork.sync(player);
    }

    private static boolean holdsKnife(Player player) {
        return player.getMainHandItem().is(ModItems.HUNTER_KNIFE.get());
    }

    private static boolean stance(Player player) {
        return player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isHunterStanceActive).orElse(false);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        boolean owns = owns(player);
        if (!owns && stance(player)) {
            player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                    .ifPresent(data -> data.setHunterStanceActive(false));
            ModNetwork.sync(player);
        }
        boolean active = owns && stance(player);
        modifier(player, Attributes.MOVEMENT_SPEED, SPEED_ID, active ? 0.25 : 0,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        modifier(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID, active ? 0.20 : 0,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        modifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID, active ? (holdsKnife(player) ? 8.0 : 4.0) : 0,
                AttributeModifier.Operation.ADDITION);

        Integer age = BARRAGE.get(player.getUUID());
        if (age == null) return;
        if (!owns || !player.isAlive() || player.isSpectator() || age >= BARRAGE_TICKS) {
            BARRAGE.remove(player.getUUID());
            return;
        }
        if (age % BARRAGE_INTERVAL == 0) strike(player, age / BARRAGE_INTERVAL);
        BARRAGE.put(player.getUUID(), age + 1);
    }

    private static void modifier(ServerPlayer player, Attribute attribute, UUID id, double amount,
                                 AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(id);
        if (current != null && current.getAmount() == amount) return;
        if (current != null) instance.removeModifier(id);
        if (amount != 0) instance.addTransientModifier(new AttributeModifier(id, "hunter_stance", amount, operation));
    }

    private static void strike(ServerPlayer player, int number) {
        boolean knife = holdsKnife(player);
        boolean focused = stance(player);
        float damage = (knife ? (focused ? 4.0F : 3.0F) : (focused ? 2.5F : 2.0F)) * ModConfigs.damage();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();

        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(BARRAGE_RANGE + 1.0), e -> CombatHandler.canTarget(player, e))) {
            if (target instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID())) continue;
            if (target.getBoundingBox().distanceToSqr(eye) > BARRAGE_RANGE * BARRAGE_RANGE
                    || !player.hasLineOfSight(target)) continue;
            Vec3 to = target.getBoundingBox().getCenter().subtract(eye);
            if (to.lengthSqr() > 1.0 && to.normalize().dot(look) < BARRAGE_CONE_COS) continue;
            Vec3 motion = target.getDeltaMovement();
            target.invulnerableTime = 0;
            if (target.hurt(player.damageSources().playerAttack(player), damage)) {
                // без отбрасывания, иначе цель вылетит из конуса после первого удара
                target.setDeltaMovement(motion);
            }
        }

        player.swing(number % 2 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, true);
        Vec3 flat = Vec3.directionFromRotation(0F, player.getYRot());
        Vec3 side = new Vec3(-flat.z, 0, flat.x);
        double tilt = number % 2 == 0 ? 0.6 : -0.6;
        for (int i = -5; i <= 5; i++) {
            double angle = i * 0.18;
            Vec3 point = eye.add(look.scale(2.2 * Math.cos(angle))).add(side.scale(2.2 * Math.sin(angle)))
                    .add(0, -0.3 + tilt * i / 5.0, 0);
            player.serverLevel().sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 2, 0.05, 0.05, 0.05, 0);
        }
        Vec3 front = eye.add(look.scale(2.0));
        player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y - 0.3, front.z,
                1, 0.4, 0.3, 0.4, 0);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6F, 1.4F + (number % 3) * 0.15F);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        BARRAGE.remove(event.getEntity().getUUID());
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }

    private static boolean owns(Player player) {
        return player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(data -> data.hasContract(DevilContract.MASTER_HUNTER)).orElse(false);
    }

    /** Бонус 40% действует на любой источник урона, включая окружение. */
    @SubscribeEvent
    public static void resistance(LivingHurtEvent event) {
        if (event.getEntity() instanceof Player player && owns(player)) {
            event.setAmount(event.getAmount() * 0.60F);
        }
    }

    /** Каждый успешный ближний удар обновляет Азарт Охотника на 4 секунды. */
    @SubscribeEvent
    public static void hit(LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getSource().getDirectEntity() instanceof ServerPlayer)
                || event.getAmount() <= 0 || !owns(player)) return;
        player.addEffect(new MobEffectInstance(ModEffects.HUNTER_DRIVE.get(), 80, 0, true, true, true));
        player.serverLevel().sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0, player.getZ(),
                8, 0.35, 0.5, 0.35, 0.1);
    }

    /** Сильная регенерация во время драйва; без поглощения и дополнительных сердец. */
    @SubscribeEvent
    public static void driveTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive() || !player.hasEffect(ModEffects.HUNTER_DRIVE.get())) return;
        if (player.tickCount % 10 == 0) player.heal(1.0F);
        if (player.tickCount % 20 == 0) {
            player.serverLevel().sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.2,
                    player.getZ(), 1, 0.2, 0.2, 0.2, 0);
        }
    }
}
