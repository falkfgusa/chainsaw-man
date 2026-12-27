package com.example.chainsawmanmod.item;

import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.server.ContractHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Амулет контракта: ПКМ заключает контракт, для Лисы ещё и призывает пасть. */
public class ContractItem extends Item {
    private final DevilContract contract;

    public ContractItem(DevilContract contract, Properties properties) {
        super(properties);
        this.contract = contract;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
                ContractHandler.sign(serverPlayer, data, contract);
                if (contract == DevilContract.FOX) {
                    ContractHandler.summonFox(serverPlayer);
                }
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
