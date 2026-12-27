package com.example.chainsawmanmod.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PlayerDevilDataProvider implements ICapabilitySerializable<CompoundTag> {
    private final PlayerDevilData data = new PlayerDevilData();
    private LazyOptional<PlayerDevilData> optional = LazyOptional.of(() -> data);

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction side) {
        return ModCapabilities.PLAYER_DEVIL_DATA.orEmpty(capability, optional);
    }

    public void invalidate() {
        optional.invalidate();
        // Новый LazyOptional нужен, чтобы reviveCaps() работал при клонировании
        optional = LazyOptional.of(() -> data);
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        data.deserializeNBT(tag);
    }
}
