package com.example.chainsawmanmod.item;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.world.AbyssTravel;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Ключ от Двери Бездны: ПКМ переносит в Бездну и обратно. */
public class AbyssDoorKeyItem extends Item {
    private static final int COOLDOWN = 60;

    public AbyssDoorKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            if (level.dimension() == AbyssTravel.ABYSS) {
                AbyssTravel.leave(serverPlayer);
            } else if (level.dimension() != Level.OVERWORLD || !AbyssTravel.enter(serverPlayer)) {
                player.displayClientMessage(Component.translatable(
                        "message." + ChainsawManMod.MOD_ID + ".abyss_wrong_dimension"), true);
                return InteractionResultHolder.fail(stack);
            }
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + ChainsawManMod.MOD_ID + ".abyss_door_key")
                .withStyle(ChatFormatting.GRAY));
    }
}
