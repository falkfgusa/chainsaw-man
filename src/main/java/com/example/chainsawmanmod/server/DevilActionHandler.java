package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.DevilAction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Серверная логика клавиш. Контракты появятся на этапе 4. */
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
                case DASH -> {
                    if (data.isTransformed()) {
                        AbilityHandler.dash(player, data);
                    } else {
                        message(player, "need_form");
                    }
                }
                case GRAPPLE -> {
                    if (data.isTransformed()) {
                        AbilityHandler.grapple(player, data);
                    } else {
                        message(player, "need_form");
                    }
                }
                case SLASH -> CombatHandler.slash(player);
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
