package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.capability.HybridType;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.BloodRules;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class BloodHudOverlay {
    private static final int WIDTH = 60;

    public static final IGuiOverlay OVERLAY = (gui, graphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) {
            return;
        }
        player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA)
                .filter(data -> BloodRules.usesBlood(player))
                .ifPresent(data -> draw(graphics, mc, data, screenWidth / 2 + 98, screenHeight - 12));
    };

    private BloodHudOverlay() {
    }

    private static void draw(GuiGraphics graphics, Minecraft mc, PlayerDevilData data, int x, int y) {
        int filled = (WIDTH - 2) * data.getBlood() / data.getMaxBlood();
        graphics.fill(x, y, x + WIDTH, y + 8, 0xFF140000);
        graphics.fill(x + 1, y + 1, x + 1 + filled, y + 7, 0xFFB00012);
        graphics.fill(x + 1, y + 1, x + 1 + filled, y + 3, 0xFFE0303A);

        String mode = "hud." + ChainsawManMod.MOD_ID + (!data.isTransformed() ? ".human"
                : data.getHybridType() == HybridType.BOMB ? ".bomb"
                : data.getHybridType() == HybridType.CROSSBOW ? ".crossbow"
                : data.getHybridType() == HybridType.KATANA ? ".katana"
                : data.getHybridType() == HybridType.WAR ? ".war" : ".devil");
        graphics.drawString(mc.font, Component.translatable(mode), x, y - 20,
                data.isTransformed() ? 0xFFFF4040 : 0xFFDDDDDD);
        graphics.drawString(mc.font, data.getBlood() + "/" + data.getMaxBlood(), x, y - 10, 0xFFFFFFFF);
    }
}
