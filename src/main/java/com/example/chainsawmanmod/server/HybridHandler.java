package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.capability.HybridType;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;

/** Смена класса гибрида предметами. */
public final class HybridHandler {
    private HybridHandler() {
    }

    public static void change(ServerPlayer player, PlayerDevilData data, HybridType type) {
        AbilityHandler.stopVortex(player);
        BombHandler.stopFlight(player);
        CrossbowHandler.stopBarrage(player);
        KatanaHandler.cancel(player);
        WarHandler.stop(player);
        BloodHandler.stop(player);
        data.setHybridType(type);
        if (type != HybridType.NONE) {
            data.setBlood(data.getMaxBlood());
        }
        ModNetwork.sync(player);
    }
}
