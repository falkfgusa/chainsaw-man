package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.network.DevilAction;
import com.example.chainsawmanmod.network.ModNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Серверная логика клавиш. Способности наполняются на этапах 2-4. */
public final class DevilActionHandler {
    private DevilActionHandler() {
    }

    public static void handle(ServerPlayer player, DevilAction action) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            switch (action) {
                case TRANSFORM -> transform(player, data);
                case DASH, GRAPPLE -> {
                    if (data.isTransformed()) {
                        message(player, "not_ready");
                    } else {
                        message(player, "need_form");
                    }
                }
                case FOX_CONTRACT -> message(player,
                        data.hasContract(DevilContract.FOX) ? "not_ready" : "no_contract");
            }
        });
    }

    private static void transform(ServerPlayer player, PlayerDevilData data) {
        if (!data.isHybrid()) {
            message(player, "not_hybrid");
            return;
        }
        if (!data.isTransformed() && data.getBlood() == 0) {
            message(player, "no_blood");
            return;
        }
        data.setTransformed(!data.isTransformed());
        ModNetwork.sync(player);
        message(player, data.isTransformed() ? "transformed" : "reverted");
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
