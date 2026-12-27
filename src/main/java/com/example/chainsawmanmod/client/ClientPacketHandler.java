package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.SyncDevilDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class ClientPacketHandler {
    private ClientPacketHandler() {
    }

    public static void handleSync(SyncDevilDataPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(packet.entityId()) instanceof Player player) {
            player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                    .ifPresent(data -> data.deserializeNBT(packet.data()));
        }
    }
}
