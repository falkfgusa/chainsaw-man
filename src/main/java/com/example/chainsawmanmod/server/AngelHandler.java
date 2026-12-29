package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.item.AngelSpearItem;
import com.example.chainsawmanmod.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Копьё Ангела: призыв, удар сквозь броню и щиты, запрет выбрасывать и прятать. */
@Mod.EventBusSubscriber(modid = ChainsawManMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AngelHandler {
    private static final int XP_LEVELS = 3;
    private static final ResourceKey<DamageType> SPEAR = ResourceKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation(ChainsawManMod.MOD_ID, "angel_spear"));

    private AngelHandler() {
    }

    static boolean summon(ServerPlayer player) {
        if (!player.getAbilities().instabuild && player.experienceLevel < XP_LEVELS) {
            message(player, "no_xp");
            return false;
        }
        ItemStack held = player.getMainHandItem();
        if (!held.isEmpty() && !isSpear(held)) {
            int free = player.getInventory().getFreeSlot();
            if (free < 0) {
                message(player, "hand_full");
                return false;
            }
            player.getInventory().setItem(free, held);
        }
        if (!player.getAbilities().instabuild) {
            player.giveExperienceLevels(-XP_LEVELS);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, AngelSpearItem.create(ModItems.ANGEL_SPEAR.get(), player));
        player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1.2, player.getZ(), 50, 0.4, 0.8, 0.4, 0.05);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.8F);
        return true;
    }

    private static boolean isSpear(ItemStack stack) {
        return stack.getItem() instanceof AngelSpearItem;
    }

    @SubscribeEvent
    public static void attack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !player.getMainHandItem().is(ModItems.ANGEL_SPEAR.get())
                || !(event.getTarget() instanceof LivingEntity target)) {
            return;
        }
        event.setCanceled(true); // вместо обычного удара: свой тип урона
        if (!CombatHandler.canTarget(player, target)) {
            return;
        }
        float charge = player.getAttackStrengthScale(0.5F);
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.2F + charge * charge * 0.8F);
        if (target.getMobType() == MobType.UNDEAD) {
            damage *= 2F;
        }
        DamageSource source = new DamageSource(player.level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SPEAR), player);
        if (target.hurt(source, damage)) {
            target.setSecondsOnFire(5);
            player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                    target.getX(), target.getY(0.6), target.getZ(), 12, 0.3, 0.3, 0.3, 0.1);
        }
        player.resetAttackStrengthTicker();
    }

    @SubscribeEvent
    public static void toss(ItemTossEvent event) {
        ItemStack stack = event.getEntity().getItem();
        if (isSpear(stack)) {
            event.setCanceled(true);
            event.getPlayer().getInventory().add(stack.copy());
        }
    }

    /** Страховка: копьё не существует в виде предмета на земле (смерть и прочее). */
    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ItemEntity item && isSpear(item.getItem())) {
            event.setCanceled(true);
        }
    }

    /** Рамки, стойки для брони и тихони копьё не получают. */
    @SubscribeEvent
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (isSpear(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void interactAt(PlayerInteractEvent.EntityInteractSpecific event) {
        if (isSpear(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        ItemStack carried = player.containerMenu.getCarried();
        if (isSpear(carried) && AngelSpearItem.expired(carried, player)) {
            player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        if (player.containerMenu != player.inventoryMenu) {
            takeBack(player, player.containerMenu);
        }
    }

    @SubscribeEvent
    public static void close(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getContainer() != player.inventoryMenu) {
            takeBack(player, event.getContainer());
        }
    }

    /** Копьё из чужого слота возвращается владельцу (или исчезает, если некуда). */
    private static void takeBack(Player player, AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot.container != player.getInventory() && isSpear(slot.getItem())) {
                ItemStack stack = slot.getItem().copy();
                slot.set(ItemStack.EMPTY);
                player.getInventory().add(stack);
            }
        }
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
