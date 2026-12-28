package com.example.chainsawmanmod.menu;

import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.item.ContractItem;
import com.example.chainsawmanmod.registry.ModMenus;
import com.example.chainsawmanmod.server.ContractSlotHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/** Два слота контрактов и инвентарь игрока. */
public class ContractMenu extends AbstractContainerMenu {
    public static final int SLOT_1_X = 52;
    public static final int SLOT_2_X = 108;
    public static final int SLOT_Y = 30;

    public ContractMenu(int id, Inventory inventory) {
        super(ModMenus.CONTRACTS.get(), id);
        PlayerDevilData data = inventory.player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .orElse(new PlayerDevilData());
        addSlot(new SlotItemHandler(data.slots(), 0, SLOT_1_X, SLOT_Y));
        addSlot(new SlotItemHandler(data.slots(), 1, SLOT_2_X, SLOT_Y));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    /** Гибрид пытается надеть контракт мышью, шифтом или цифрой: пишем в чат. */
    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        if (player instanceof ServerPlayer serverPlayer && slotId >= 0 && slotId < slots.size()
                && player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isHybrid).orElse(false)) {
            boolean toContractSlot = slotId < 2 && (getCarried().getItem() instanceof ContractItem
                    || type == ClickType.SWAP && button >= 0 && button < 9
                    && player.getInventory().getItem(button).getItem() instanceof ContractItem);
            boolean shift = slotId >= 2 && type == ClickType.QUICK_MOVE
                    && slots.get(slotId).getItem().getItem() instanceof ContractItem;
            if (toContractSlot || shift) {
                ContractSlotHandler.denyHybrid(serverPlayer);
            }
        }
        super.clicked(slotId, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved;
        if (index < 2) {
            moved = moveItemStackTo(stack, 2, slots.size(), true);
        } else if (stack.getItem() instanceof ContractItem) {
            moved = moveItemStackTo(stack, 0, 2, false);
        } else {
            moved = index < 29
                    ? moveItemStackTo(stack, 29, slots.size(), false)
                    : moveItemStackTo(stack, 2, 29, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive();
    }
}
