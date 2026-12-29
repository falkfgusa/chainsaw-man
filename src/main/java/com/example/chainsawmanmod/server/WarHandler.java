package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.ModConfigs;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.item.AngelSpearItem;
import com.example.chainsawmanmod.item.WarWeaponItem;
import com.example.chainsawmanmod.network.EffectPacket;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Гибрид Войны: превращение предмета в оружие, военный залп, пассивка и общий множитель урона. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WarHandler {
    private static final int CONVERT_COST = 15;
    private static final int WEAPON_TICKS = 1200;    // 60 секунд
    private static final int VOLLEY_COST = 20;
    private static final int VOLLEY_COOLDOWN = 100;
    private static final int VOLLEY_BLADES = 6;
    private static final int VOLLEY_DELAY = 10;
    private static final int VOLLEY_INTERVAL = 4;
    private static final double VOLLEY_RANGE = 32.0;
    private static final float BLADE_DAMAGE = 6.0F;
    private static final double PASSIVE_RADIUS = 8.0;
    private static final float PVP = 0.65F;

    private static final String VOLLEY_TAG = ChainsawManMod.MOD_ID + "_war_volley";
    private static final UUID FRENZY_ID = UUID.fromString("3c5f0d91-7a43-4a1e-9b0e-52d8c6a1f4b7");

    private static final Map<UUID, Volley> VOLLEYS = new HashMap<>();

    private static final class Volley {
        int age;
        int fired;
    }

    private WarHandler() {
    }

    /** V: предмет из левой руки становится оружием в правой. */
    static void convert(ServerPlayer player, PlayerDevilData data) {
        ItemStack source = player.getOffhandItem();
        if (source.isEmpty()) {
            message(player, "war_no_item");
            return;
        }
        // Шалкеры, мешки и временное оружие не переплавляются, чтобы не терять содержимое
        if (source.getItem() instanceof AngelSpearItem || !source.getItem().canFitInsideContainerItems()
                || (source.hasTag() && source.getTag().contains("Items"))) {
            message(player, "war_bad_item");
            return;
        }
        if (data.getBlood() < CONVERT_COST) {
            message(player, "no_blood");
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!held.isEmpty() && !(held.getItem() instanceof WarWeaponItem)) {
            int free = player.getInventory().getFreeSlot();
            if (free < 0) {
                message(player, "hand_full");
                return;
            }
            player.getInventory().setItem(free, held);
        }
        Item weapon = switch (rank(source)) {
            case 4 -> ModItems.APOCALYPSE_BLADE.get();
            case 3 -> ModItems.WAR_GREATSWORD.get();
            case 2 -> ModItems.WAR_SPEAR.get();
            default -> ModItems.WAR_CLUB.get();
        };
        if (!player.getAbilities().instabuild) {
            source.shrink(1); // расходуется один предмет
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, AngelSpearItem.create(weapon, player, WEAPON_TICKS));
        player.serverLevel().sendParticles(CombatHandler.BLOOD_DUST,
                player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.5, 0.7, 0.5, 0);
        sound(player, SoundEvents.ANVIL_USE, 0.6F);
        TransformationHandler.spend(player, data, CONVERT_COST);
    }

    private static int rank(ItemStack stack) {
        String id = String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem()));
        if (id.contains("netherite") || id.contains("nether_star") || id.contains("ancient_debris")) {
            return 4;
        }
        if (id.contains("diamond") || id.contains("emerald")) {
            return 3;
        }
        return id.contains("iron") || id.contains("gold") ? 2 : 1;
    }

    /** Великий меч бьёт по площади, клинок апокалипсиса открывает взрывной разлом. */
    @SubscribeEvent
    public static void attack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(player.getMainHandItem().getItem() instanceof WarWeaponItem weapon)
                || !(event.getTarget() instanceof LivingEntity target) || !CombatHandler.canTarget(player, target)
                || weapon.rank() < 3 || player.getAttackStrengthScale(0.5F) < 0.9F) {
            return;
        }
        boolean rift = weapon.rank() == 4;
        double radius = rift ? 3.5 : 2.5;
        float damage = rift ? 9.0F : 6.0F;
        Vec3 center = target.getBoundingBox().getCenter();
        for (LivingEntity other : player.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(radius),
                e -> e != target && CombatHandler.canTarget(player, e))) {
            if (other.hurt(rift ? player.damageSources().explosion(player, player)
                    : player.damageSources().playerAttack(player), other instanceof Player ? damage * PVP : damage)) {
                other.knockback(0.6, player.getX() - other.getX(), player.getZ() - other.getZ());
                other.hurtMarked = true;
            }
        }
        player.serverLevel().sendParticles(rift ? ParticleTypes.EXPLOSION : ParticleTypes.SWEEP_ATTACK,
                center.x, center.y, center.z, 6, radius * 0.4, 0.3, radius * 0.4, 0);
        if (rift) {
            player.serverLevel().sendParticles(ParticleTypes.LAVA, center.x, center.y, center.z, 16, 1.0, 0.2, 1.0, 0);
            sound(player, SoundEvents.GENERIC_EXPLODE, 0.8F);
            ExplosionRules.breakBlocks(player, center, 2.0F);
        }
    }

    static void volley(ServerPlayer player, PlayerDevilData data) {
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong(VOLLEY_TAG);
        if (VOLLEYS.containsKey(player.getUUID()) || now >= last && now - last < VOLLEY_COOLDOWN) {
            return;
        }
        if (data.getBlood() < VOLLEY_COST) {
            message(player, "no_blood");
            return;
        }
        player.getPersistentData().putLong(VOLLEY_TAG, now);
        VOLLEYS.put(player.getUUID(), new Volley());
        ModNetwork.effect(player, EffectPacket.Type.VOLLEY_START, -1, Vec3.ZERO);
        sound(player, SoundEvents.TRIDENT_RETURN, 0.7F);
        TransformationHandler.spend(player, data, VOLLEY_COST);
    }

    static void stop(Player player) {
        if (VOLLEYS.remove(player.getUUID()) != null && player instanceof ServerPlayer serverPlayer) {
            ModNetwork.effect(serverPlayer, EffectPacket.Type.VOLLEY_STOP, -1, Vec3.ZERO);
        }
    }

    private static void fire(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(VOLLEY_RANGE)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end,
                new AABB(eye, end).inflate(1.0),
                e -> e instanceof LivingEntity living && CombatHandler.canTarget(player, living));
        if (hit != null && hit.getEntity() instanceof LivingEntity target) {
            end = target.getBoundingBox().getCenter();
            target.invulnerableTime = 0;
            float damage = target instanceof Player ? BLADE_DAMAGE * PVP : BLADE_DAMAGE;
            FinisherHandler.during(player,
                    () -> target.hurt(player.damageSources().playerAttack(player), damage));
        }
        Vec3 start = eye.subtract(Vec3.directionFromRotation(0F, player.getYRot())).add(0, 0.4, 0);
        Vec3 line = end.subtract(start);
        int points = (int) Math.min(32, line.length() * 1.5);
        for (int i = 1; i <= points; i++) {
            Vec3 p = start.add(line.scale((double) i / points));
            player.serverLevel().sendParticles(CombatHandler.BLOOD_DUST, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0);
        }
        player.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        sound(player, SoundEvents.TRIDENT_THROW, 1.4F);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        boolean war = data != null && data.getHybridType() == HybridType.WAR && player.isAlive()
                && !player.isSpectator();
        Volley volley = VOLLEYS.get(player.getUUID());
        if (volley != null) {
            if (!war || !data.isTransformed()) {
                stop(player);
            } else if (++volley.age >= VOLLEY_DELAY && (volley.age - VOLLEY_DELAY) % VOLLEY_INTERVAL == 0) {
                fire(player);
                ModNetwork.effect(player, EffectPacket.Type.VOLLEY_SHOT, -1, Vec3.ZERO);
                if (++volley.fired >= VOLLEY_BLADES) {
                    stop(player);
                }
            }
        }
        if (player.tickCount % 10 == 0) {
            updateFrenzy(player, war);
        }
    }

    /** 3+ врага рядом: скорость атаки +25%, а урон по игроку −20% (см. hurt). */
    private static void updateFrenzy(ServerPlayer player, boolean war) {
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed == null) {
            return;
        }
        boolean active = war && player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(PASSIVE_RADIUS),
                e -> e != player && e.isAlive()
                        && (e instanceof Enemy || e instanceof Mob mob && mob.getTarget() == player)).size() >= 3;
        if (active && speed.getModifier(FRENZY_ID) == null) {
            speed.addTransientModifier(new AttributeModifier(FRENZY_ID, ChainsawManMod.MOD_ID + ":war_frenzy",
                    0.25, AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!active && speed.getModifier(FRENZY_ID) != null) {
            speed.removeModifier(FRENZY_ID);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != event.getEntity()
                && attacker.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.isHybrid() || java.util.Arrays.stream(
                        com.example.chainsawmanmod.capability.DevilContract.values()).anyMatch(d::hasContract))
                .orElse(false)) {
            event.setAmount(event.getAmount() * ModConfigs.damage());
        }
        if (event.getEntity() instanceof ServerPlayer victim) {
            AttributeInstance speed = victim.getAttribute(Attributes.ATTACK_SPEED);
            if (speed != null && speed.getModifier(FRENZY_ID) != null) {
                event.setAmount(event.getAmount() * 0.8F);
            }
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        stop(event.getEntity());
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        stop(event.getEntity());
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            Volley volley = VOLLEYS.get(target.getUUID());
            if (volley != null) {
                ModNetwork.effectTo(target, viewer, EffectPacket.Type.VOLLEY_START, -1, Vec3.ZERO);
                for (int i = 0; i < volley.fired; i++) {
                    ModNetwork.effectTo(target, viewer, EffectPacket.Type.VOLLEY_SHOT, -1, Vec3.ZERO);
                }
            }
        }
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
