package com.example.chainsawmanmod.capability;

import com.example.chainsawmanmod.registry.ModItems;
import net.minecraft.world.entity.player.Player;

/** Кто пользуется шкалой крови: гибриды и заключившие контракт с Будущим. */
public final class BloodRules {
    private BloodRules() {
    }

    public static boolean hasFuture(Player player) {
        return player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(d -> d.hasContract(DevilContract.FUTURE)).orElse(false)
                || player.getInventory().countItem(ModItems.FUTURE_CONTRACT.get()) > 0;
    }

    public static boolean usesBlood(Player player) {
        return player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .map(PlayerDevilData::isHybrid).orElse(false) || hasFuture(player);
    }
}
