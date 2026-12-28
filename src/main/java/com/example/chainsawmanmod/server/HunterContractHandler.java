package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.ModNetwork;
import com.example.chainsawmanmod.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Пассивные бонусы Первоклассного Охотника и боевой драйв. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HunterContractHandler {
    private HunterContractHandler() {}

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

    /** Тактический нож удваивает базовый бонус урона с +4 до +8. */
    @SubscribeEvent
    public static void knifeBonus(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !owns(player)) return;
        ItemStack held = player.getMainHandItem();
        ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(held.getItem());
        if (id != null && "chainsawmanmod".equals(id.getNamespace()) && "hunter_knife".equals(id.getPath())
                && event.getTarget() instanceof LivingEntity target) {
            target.hurt(player.damageSources().playerAttack(player), 4.0F);
        }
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
