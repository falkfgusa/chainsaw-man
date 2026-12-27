package com.example.chainsawmanmod.network;

import com.example.chainsawmanmod.server.DevilActionHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: игрок нажал клавишу. Все проверки выполняет сервер. */
public record KeyActionPacket(DevilAction action) {
    public static void encode(KeyActionPacket packet, FriendlyByteBuf buf) {
        buf.writeEnum(packet.action);
    }

    public static KeyActionPacket decode(FriendlyByteBuf buf) {
        return new KeyActionPacket(buf.readEnum(DevilAction.class));
    }

    public static void handle(KeyActionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                DevilActionHandler.handle(player, packet.action);
            }
        });
        context.setPacketHandled(true);
    }
}
