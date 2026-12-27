package com.example.chainsawmanmod.network;

import com.example.chainsawmanmod.client.ClientPacketHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Сервер -> клиент: актуальные данные игрока. */
public record SyncDevilDataPacket(int entityId, CompoundTag data) {
    public static void encode(SyncDevilDataPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.entityId);
        buf.writeNbt(packet.data);
    }

    public static SyncDevilDataPacket decode(FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        CompoundTag tag = buf.readNbt();
        return new SyncDevilDataPacket(entityId, tag == null ? new CompoundTag() : tag);
    }

    public static void handle(SyncDevilDataPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.handleSync(packet)));
        context.setPacketHandled(true);
    }
}
