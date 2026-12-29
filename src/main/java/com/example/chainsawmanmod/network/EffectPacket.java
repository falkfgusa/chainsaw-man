package com.example.chainsawmanmod.network;

import com.example.chainsawmanmod.client.ClientPacketHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Сервер -> клиент: анимация или цепь игрока.
 * targetId: id притягиваемой цели или -1, тогда цепь идёт в точку anchor.
 */
public record EffectPacket(int playerId, Type type, int targetId, Vec3 anchor) {
    public enum Type {
        SLASH, VORTEX_START, VORTEX_STOP, CHAIN_START, CHAIN_STOP, FLIGHT_START, FLIGHT_STOP, BARRAGE_START, BARRAGE_STOP, STANCE_START, STANCE_STOP, SPIN, VOLLEY_START, VOLLEY_SHOT, VOLLEY_STOP, BLITZ, IAIDO
    }

    public static void encode(EffectPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.playerId);
        buf.writeEnum(packet.type);
        buf.writeInt(packet.targetId);
        buf.writeDouble(packet.anchor.x);
        buf.writeDouble(packet.anchor.y);
        buf.writeDouble(packet.anchor.z);
    }

    public static EffectPacket decode(FriendlyByteBuf buf) {
        return new EffectPacket(buf.readVarInt(), buf.readEnum(Type.class), buf.readInt(),
                new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));
    }

    public static void handle(EffectPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.handleEffect(packet)));
        context.setPacketHandled(true);
    }
}
