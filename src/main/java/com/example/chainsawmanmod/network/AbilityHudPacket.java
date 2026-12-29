package com.example.chainsawmanmod.network;

import com.example.chainsawmanmod.client.ClientAbilityState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** КД способностей гибрида для HUD. charges < 0: у G нет зарядов. */
public record AbilityHudPacket(int vTicks, int gTicks, int charges) {
    public static void encode(AbilityHudPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.vTicks);
        buf.writeVarInt(packet.gTicks);
        buf.writeByte(packet.charges);
    }

    public static AbilityHudPacket decode(FriendlyByteBuf buf) {
        return new AbilityHudPacket(buf.readVarInt(), buf.readVarInt(), buf.readByte());
    }

    public static void handle(AbilityHudPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientAbilityState.accept(packet.vTicks, packet.gTicks, packet.charges)));
        context.get().setPacketHandled(true);
    }
}
