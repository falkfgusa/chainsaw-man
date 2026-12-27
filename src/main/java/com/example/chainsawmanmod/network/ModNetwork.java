package com.example.chainsawmanmod.network;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ChainsawManMod.MOD_ID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private ModNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, KeyActionPacket.class,
                KeyActionPacket::encode, KeyActionPacket::decode, KeyActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SyncDevilDataPacket.class,
                SyncDevilDataPacket::encode, SyncDevilDataPacket::decode, SyncDevilDataPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendAction(DevilAction action) {
        CHANNEL.sendToServer(new KeyActionPacket(action));
    }

    /** Отправляет данные самому игроку и всем, кто его видит. Вызывать после любых изменений. */
    public static void sync(ServerPlayer player) {
        player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data ->
                CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                        new SyncDevilDataPacket(player.getId(), data.serializeNBT())));
    }

    public static void syncTo(ServerPlayer target, ServerPlayer viewer) {
        target.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data ->
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                        new SyncDevilDataPacket(target.getId(), data.serializeNBT())));
    }
}
