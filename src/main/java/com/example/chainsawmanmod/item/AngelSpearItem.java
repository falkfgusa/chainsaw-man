package com.example.chainsawmanmod.item;

import net.minecraft.world.item.Item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;

/** Копьё Ангела: временное, привязано к призвавшему. */
public class AngelSpearItem extends SwordItem {
    private static final String OWNER = "angelOwner";
    private static final String EXPIRE = "angelExpire";
    private static final int LIFETIME = 500; // 25 секунд

    public AngelSpearItem(Properties properties) {
        super(Tiers.NETHERITE, 8, -2.6F, properties);
    }

    public static ItemStack create(Item item, Player owner) {
        ItemStack stack = new ItemStack(item);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putUUID(OWNER, owner.getUUID());
        tag.putLong(EXPIRE, owner.level().getGameTime() + LIFETIME);
        return stack;
    }

    public static boolean expired(ItemStack stack, Player holder) {
        CompoundTag tag = stack.getTag();
        return tag == null || !tag.hasUUID(OWNER) || !tag.getUUID(OWNER).equals(holder.getUUID())
                || holder.level().getGameTime() >= tag.getLong(EXPIRE);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player && expired(stack, player)) {
            stack.setCount(0);
        }
    }

    @Override
    public boolean onDroppedByPlayer(ItemStack item, Player player) {
        return false;
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
