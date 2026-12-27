package com.example.chainsawmanmod.item;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.BloodRules;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Пакет с кровью: выпивается гибридом, +35 крови. */
public class BloodPackItem extends Item {
    private static final int RESTORE = 35;

    public BloodPackItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        PlayerDevilData data = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null || !BloodRules.usesBlood(player) || data.getBlood() >= PlayerDevilData.MAX_BLOOD) {
            if (!level.isClientSide && data != null && !BloodRules.usesBlood(player)) {
                player.displayClientMessage(
                        Component.translatable("message." + ChainsawManMod.MOD_ID + ".not_hybrid"), true);
            }
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
                data.setBlood(data.getBlood() + RESTORE);
                ModNetwork.sync(player);
            });
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 24;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return SoundEvents.HONEY_DRINK;
    }
}
