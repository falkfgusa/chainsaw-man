package com.example.chainsawmanmod.server;

import com.example.chainsawmanmod.capability.HybridType;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.network.DevilAction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Серверная логика клавиш. Способности и контракты. */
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
                    if (data.isTransformedAs(HybridType.BLOOD)) {
                        BloodHandler.hammer(player, data);
                    } else if (data.isTransformedAs(HybridType.WAR)) {
                        WarHandler.convert(player, data);
                    } else if (data.isTransformedAs(HybridType.KATANA)) {
                        KatanaHandler.startStance(player, data);
                    } else if (data.isTransformedAs(HybridType.CROSSBOW)) {
                        CrossbowHandler.startBarrage(player, data);
                    } else if (data.isTransformedAs(HybridType.BOMB)) {
                        BombHandler.startFlight(player, data);
                    } else if (data.isTransformed()) {
                        AbilityHandler.startVortex(player, data);
                    } else {
                        message(player, "need_form");
                    }
                }
                case GRAPPLE -> {
                    if (data.isTransformedAs(HybridType.BLOOD)) {
                        BloodHandler.rain(player, data);
                    } else if (data.isTransformedAs(HybridType.WAR)) {
                        WarHandler.volley(player, data);
                    } else if (data.isTransformedAs(HybridType.KATANA)) {
                        KatanaHandler.spin(player, data);
                    } else if (data.isTransformedAs(HybridType.CROSSBOW)) {
                        CrossbowHandler.blitz(player, data);
                    } else if (data.isTransformedAs(HybridType.BOMB)) {
                        BombHandler.snipe(player, data);
                    } else if (data.isTransformed()) {
                        AbilityHandler.grapple(player, data);
                    } else {
                        message(player, "need_form");
                    }
                }
                case SHOOT -> CrossbowHandler.shoot(player);
                case SLASH -> CombatHandler.slash(player);
                case DASH_STOP -> {
                    AbilityHandler.stopVortex(player);
                    BombHandler.stopFlight(player);
                    CrossbowHandler.stopBarrage(player);
                    KatanaHandler.release(player);
                }
                case CONTRACT_SLOT_1 -> ContractHandler.activate(player, data, 0);
                case CONTRACT_SLOT_2 -> ContractHandler.activate(player, data, 1);
                case OPEN_CONTRACTS -> ContractSlotHandler.open(player);
            }
        });
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message." + ChainsawManMod.MOD_ID + "." + key), true);
    }
}
