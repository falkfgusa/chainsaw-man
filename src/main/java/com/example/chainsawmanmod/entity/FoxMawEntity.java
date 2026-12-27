package com.example.chainsawmanmod.entity;

import com.example.chainsawmanmod.server.ContractHandler;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

/** Призрачная пасть лисы: появляется, смыкается на 14-м тике и исчезает. */
public class FoxMawEntity extends Entity {
    public static final int BITE_TICK = 14;
    private static final int LIFETIME = 26;

    @Nullable
    private UUID owner;

    public FoxMawEntity(EntityType<? extends FoxMawEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void setOwner(ServerPlayer player) {
        owner = player.getUUID();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (tickCount == BITE_TICK && owner != null
                && level().getPlayerByUUID(owner) instanceof ServerPlayer player) {
            ContractHandler.bite(this, player);
        }
        if (tickCount >= LIFETIME) {
            discard();
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3.0);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
