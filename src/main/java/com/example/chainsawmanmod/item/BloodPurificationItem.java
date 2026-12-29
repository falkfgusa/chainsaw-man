package com.example.chainsawmanmod.item;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.server.HybridHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Очищение крови: выпивается гибридом и возвращает человечность. */
public class BloodPurificationItem extends Item {
    public BloodPurificationItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        boolean hybrid = player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isHybrid).orElse(false);
        if (!hybrid) {
            if (!level.isClientSide) {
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
                HybridHandler.change(player, data, HybridType.NONE);
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            });
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }
}
