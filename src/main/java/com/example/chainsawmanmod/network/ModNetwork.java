package com.example.chainsawmanmod.network;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String VERSION = "10";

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
        CHANNEL.registerMessage(id++, AbilityHudPacket.class,
                AbilityHudPacket::encode, AbilityHudPacket::decode, AbilityHudPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, EffectPacket.class,
                EffectPacket::encode, EffectPacket::decode, EffectPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void effect(ServerPlayer player, EffectPacket.Type type, int targetId, Vec3 anchor) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new EffectPacket(player.getId(), type, targetId, anchor));
    }

    /** Уже идущий эффект для игрока, который только что увидел его владельца. */
    public static void effectTo(ServerPlayer player, ServerPlayer viewer, EffectPacket.Type type,
                                int targetId, Vec3 anchor) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                new EffectPacket(player.getId(), type, targetId, anchor));
    }

    /** Взмах свой клиент проигрывает сам, поэтому только окружающим. */
    public static void slashToOthers(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player),
                new EffectPacket(player.getId(), EffectPacket.Type.SLASH, -1, Vec3.ZERO));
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
