package com.example.chainsawmanmod.advancement;

import com.example.chainsawmanmod.ChainsawManMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Выдаёт достижения с триггером impossible: их условия проверяет код мода. */
public final class ModAdvancements {
    public static final String DEVIL_HEART = "devil_heart";
    public static final String BLOOD_THIRST = "blood_thirst";
    public static final String PRICE_OF_POWER = "price_of_power";

    private ModAdvancements() {
    }

    public static void award(ServerPlayer player, String name) {
        Advancement advancement = player.server.getAdvancements()
                .getAdvancement(new ResourceLocation(ChainsawManMod.MOD_ID, name));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "done"); // повторная выдача ничего не делает
        }
    }
}
