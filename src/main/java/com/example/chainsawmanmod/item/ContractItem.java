package com.example.chainsawmanmod.item;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.server.ContractSlotHandler;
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

import javax.annotation.Nullable;
import java.util.List;

/** Свиток контракта. ПКМ открывает слоты, сам контракт действует только из слота. */
public class ContractItem extends Item {
    private final DevilContract contract;

    public ContractItem(DevilContract contract, Properties properties) {
        super(properties);
        this.contract = contract;
    }

    public DevilContract contract() {
        return contract;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                    .map(PlayerDevilData::isHybrid).orElse(false)) {
                ContractSlotHandler.denyHybrid(serverPlayer);
            } else {
                ContractSlotHandler.open(serverPlayer);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        String prefix = "tooltip." + ChainsawManMod.MOD_ID + ".";
        lines.add(Component.translatable(prefix + contract.id()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        lines.add(Component.translatable(prefix + "price", contract.price() / 2).withStyle(ChatFormatting.RED));
        if (contract.slots() == 2) {
            lines.add(Component.translatable(prefix + "both_slots").withStyle(ChatFormatting.GOLD));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return contract == DevilContract.MASTER_HUNTER;
    }
}
