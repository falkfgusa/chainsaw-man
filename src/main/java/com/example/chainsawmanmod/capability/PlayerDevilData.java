package com.example.chainsawmanmod.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;

import java.util.EnumSet;

/** Данные игрока. Изменяются только на сервере, затем синхронизируются с клиентами. */
public class PlayerDevilData {
    public static final int MAX_BLOOD = 100;

    private boolean hybrid;
    private boolean transformed;
    private int blood = MAX_BLOOD;
    private final EnumSet<DevilContract> contracts = EnumSet.noneOf(DevilContract.class);

    public boolean isHybrid() {
        return hybrid;
    }

    public void setHybrid(boolean value) {
        hybrid = value;
        if (!value) {
            transformed = false;
        }
    }

    public boolean isTransformed() {
        return transformed;
    }

    public void setTransformed(boolean value) {
        transformed = value && hybrid && blood > 0;
    }

    public int getBlood() {
        return blood;
    }

    public void setBlood(int value) {
        blood = Mth.clamp(value, 0, MAX_BLOOD);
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

    public boolean hasContract(DevilContract contract) {
        return contracts.contains(contract);
    }

    public void setContract(DevilContract contract, boolean value) {
        if (value) {
            contracts.add(contract);
        } else {
            contracts.remove(contract);
        }
    }

    public void copyFrom(PlayerDevilData other) {
        deserializeNBT(other.serializeNBT());
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("hybrid", hybrid);
        tag.putBoolean("transformed", transformed);
        tag.putInt("blood", blood);
        ListTag list = new ListTag();
        contracts.forEach(c -> list.add(StringTag.valueOf(c.id())));
        tag.put("contracts", list);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        hybrid = tag.getBoolean("hybrid");
        blood = tag.contains("blood") ? Mth.clamp(tag.getInt("blood"), 0, MAX_BLOOD) : MAX_BLOOD;
        transformed = tag.getBoolean("transformed") && hybrid && blood > 0;
        contracts.clear();
        ListTag list = tag.getList("contracts", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            DevilContract contract = DevilContract.byId(list.getString(i));
            if (contract != null) {
                contracts.add(contract);
            }
        }
    }
}
