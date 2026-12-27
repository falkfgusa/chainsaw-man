package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.DevilAction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Серверная логика клавиш. Спецприёмы и контракты появятся на этапах 3-4. */
public final class DevilActionHandler {
    private DevilActionHandler() {
    }

    public static void handle(ServerPlayer player, DevilAction action) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            switch (action) {
                case TRANSFORM -> TransformationHandler.toggle(player, data);
                case DASH, GRAPPLE -> message(player, data.isTransformed() ? "not_ready" : "need_form");
                case FOX_CONTRACT -> message(player,
                        data.hasContract(DevilContract.FOX) ? "not_ready" : "no_contract");
            }
        });
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
