package com.example.chainsawmanmod.capability;

import com.example.chainsawmanmod.item.ContractItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

/** Данные игрока. Изменяются только на сервере, затем синхронизируются с клиентами. */
public class PlayerDevilData {
    public static final int MAX_BLOOD = 100;
    public static final int CONTRACT_SLOTS = 2;
    public static final int RECOIL_TICKS = 900; // 45 секунд

    private HybridType hybridType = HybridType.NONE;
    private boolean transformed;
    private boolean isHunterStanceActive;
    private int blood = MAX_BLOOD;
    private int maxBlood = MAX_BLOOD;
    private final ItemStackHandler slots = new ItemStackHandler(CONTRACT_SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return stack.getItem() instanceof ContractItem item && canEquip(slot, item.contract());
        }
    };
    /** Контракты, за которые цена уже взята: по ним замечаем снятие. */
    private final EnumSet<DevilContract> paid = EnumSet.noneOf(DevilContract.class);
    private final EnumMap<DevilContract, Integer> recoil = new EnumMap<>(DevilContract.class);
    private final EnumMap<DevilContract, Integer> cooldowns = new EnumMap<>(DevilContract.class);

    public boolean isHybrid() {
        return hybridType != HybridType.NONE;
    }

    public HybridType getHybridType() {
        return hybridType;
    }

    /** Смена класса всегда возвращает в человеческий облик. */
    public void setHybridType(HybridType type) {
        if (hybridType != type) {
            hybridType = type;
            transformed = false;
        }
    }

    /** Совместимость: true делает человека Бензопилой, false снимает любой класс. */
    public void setHybrid(boolean value) {
        if (!value) {
            setHybridType(HybridType.NONE);
        } else if (!isHybrid()) {
            setHybridType(HybridType.CHAINSAW);
        }
    }

    public boolean isHunterStanceActive() {
        return isHunterStanceActive;
    }

    public void setHunterStanceActive(boolean value) {
        isHunterStanceActive = value;
    }

    public boolean isTransformed() {
        return transformed;
    }

    public boolean isTransformedAs(HybridType type) {
        return transformed && hybridType == type;
    }

    public void setTransformed(boolean value) {
        transformed = value && hybridType.hasForm() && blood > 0;
    }

    public int getBlood() { return blood; }
    public int getMaxBlood() { return maxBlood; }
    public void setMaxBlood(int value) { maxBlood = Math.max(MAX_BLOOD, value); if (blood > maxBlood) blood = maxBlood; }

    public void setBlood(int value) {
        blood = Mth.clamp(value, 0, maxBlood);
        if (blood == 0) {
            transformed = false;
        }
    }

    /** Тратит кровь, только если её хватает. */
    public boolean consumeBlood(int amount) {
        if (amount < 0 || blood < amount) {
            return false;
        }
        setBlood(blood - amount);
        return true;
    }

    public ItemStackHandler slots() {
        return slots;
    }

    @Nullable
    public DevilContract contractIn(int slot) {
        return slots.getStackInSlot(slot).getItem() instanceof ContractItem item ? item.contract() : null;
    }

    public boolean hasContract(DevilContract contract) {
        for (int i = 0; i < CONTRACT_SLOTS; i++) {
            if (contractIn(i) == contract) {
                return true;
            }
        }
        return false;
    }

    /** Можно ли положить контракт в слот (прежнее содержимое этого слота заменяется). */
    public boolean canEquip(int slot, DevilContract contract) {
        if (isHybrid()) {
            return false;
        }
        DevilContract other = contractIn(1 - slot);
        return other == null || (other != contract && other.slots() == 1 && contract.slots() == 1);
    }

    /** Для команды: надевает в свободный слот или убирает. */
    public void setContract(DevilContract contract, ItemStack stack, boolean value) {
        for (int i = 0; i < CONTRACT_SLOTS; i++) {
            if (value && !hasContract(contract) && contractIn(i) == null && canEquip(i, contract)) {
                slots.setStackInSlot(i, stack);
            } else if (!value && contractIn(i) == contract) {
                slots.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    public EnumSet<DevilContract> paid() {
        return paid;
    }

    public Map<DevilContract, Integer> recoil() {
        return recoil;
    }

    public int recoilTicks(DevilContract contract) {
        return recoil.getOrDefault(contract, 0);
    }

    public int cooldownTicks(DevilContract contract) {
        return cooldowns.getOrDefault(contract, 0);
    }

    public void startCooldown(DevilContract contract) {
        if (contract.cooldown() > 0) {
            cooldowns.put(contract, contract.cooldown());
        }
    }

    public void tickTimers() {
        tickDown(recoil);
        tickDown(cooldowns);
    }

    private static void tickDown(EnumMap<DevilContract, Integer> map) {
        map.replaceAll((contract, ticks) -> ticks - 1);
        map.values().removeIf(ticks -> ticks <= 0);
    }

    public void clearTimers() {
        recoil.clear();
        cooldowns.clear();
    }

    public void copyFrom(PlayerDevilData other) {
        deserializeNBT(other.serializeNBT());
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("hybridType", hybridType.id());
        tag.putBoolean("transformed", transformed);
        tag.putInt("blood", blood);
        tag.putBoolean("hunterStance", isHunterStanceActive);
        tag.putInt("maxBlood", maxBlood);
        tag.put("slots", slots.serializeNBT());
        CompoundTag paidTag = new CompoundTag();
        paid.forEach(c -> paidTag.putBoolean(c.id(), true));
        tag.put("paid", paidTag);
        tag.put("recoil", write(recoil));
        tag.put("cooldowns", write(cooldowns));
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        // Старые миры хранили только флаг "hybrid"
        hybridType = tag.contains("hybridType") ? HybridType.byId(tag.getString("hybridType"))
                : tag.getBoolean("hybrid") ? HybridType.CHAINSAW : HybridType.NONE;
        maxBlood = tag.contains("maxBlood") ? Math.max(MAX_BLOOD, tag.getInt("maxBlood")) : MAX_BLOOD;
        blood = tag.contains("blood") ? Mth.clamp(tag.getInt("blood"), 0, maxBlood) : MAX_BLOOD;
        transformed = tag.getBoolean("transformed") && hybridType.hasForm() && blood > 0;
        for (int i = 0; i < CONTRACT_SLOTS; i++) {
            slots.setStackInSlot(i, ItemStack.EMPTY);
        }
        if (tag.contains("slots")) {
            slots.deserializeNBT(tag.getCompound("slots"));
        }
        isHunterStanceActive = tag.getBoolean("hunterStance");
        paid.clear();
        for (DevilContract contract : DevilContract.values()) {
            if (tag.getCompound("paid").getBoolean(contract.id())) {
                paid.add(contract);
            }
        }
        read(tag.getCompound("recoil"), recoil);
        read(tag.getCompound("cooldowns"), cooldowns);
    }

    private static CompoundTag write(Map<DevilContract, Integer> map) {
        CompoundTag tag = new CompoundTag();
        map.forEach((contract, ticks) -> tag.putInt(contract.id(), ticks));
        return tag;
    }

    private static void read(CompoundTag tag, Map<DevilContract, Integer> map) {
        map.clear();
        for (DevilContract contract : DevilContract.values()) {
            int ticks = tag.getInt(contract.id());
            if (ticks > 0) {
                map.put(contract, ticks);
            }
        }
    }
}
