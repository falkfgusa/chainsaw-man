package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.capability.HybridType;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Значки двух слотов с КД слева от хотбара и затемнение краёв экрана. */
public final class ContractHudOverlay {
    private static final ResourceLocation VIGNETTE =
            new ResourceLocation(ChainsawManMod.MOD_ID, "textures/gui/contract_vignette.png");

    public static final IGuiOverlay SLOTS = (gui, graphics, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            return;
        }
        mc.player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            if (data.isHybrid()) {
                int left = width / 2 - 91 - 74;
                String type = data.getHybridType().id();
                ability(graphics, mc, type + "_v", ModKeyMappings.DASH, left, height - 20,
                        ClientAbilityState.vTicks(), data.getHybridType() == HybridType.CHAINSAW ? 60 : data.getHybridType() == HybridType.KATANA ? 20 : data.getHybridType() == HybridType.BLOOD ? 80 : 10, -1);
                ability(graphics, mc, type + "_g", ModKeyMappings.GRAPPLE, left + 22, height - 20,
                        ClientAbilityState.gTicks(), gCooldown(data.getHybridType()), ClientAbilityState.charges());
                return;
            }
            if (data.contractIn(0) == null && data.contractIn(1) == null) {
                return;
            }
            int x = width / 2 - 91 - 74;
            int y = height - 20;
            slot(graphics, mc, data, 0, ModKeyMappings.SLOT_1, x, y);
            slot(graphics, mc, data, 1, ModKeyMappings.SLOT_2, x + 22, y);
        });
    };

    public static final IGuiOverlay DARKNESS = (gui, graphics, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        mc.player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).ifPresent(data -> {
            float alpha = 0F;
            for (DevilContract contract : DevilContract.values()) {
                if (data.hasContract(contract) || data.recoilTicks(contract) > 0) {
                    alpha = Math.max(alpha, contract.darkening());
                }
            }
            if (alpha > 0F) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                graphics.setColor(1F, 1F, 1F, alpha);
                graphics.blit(VIGNETTE, 0, 0, width, height, 0F, 0F, 256, 256, 256, 256);
                graphics.setColor(1F, 1F, 1F, 1F);
            }
        });
    };

    private ContractHudOverlay() {
    }

    private static int gCooldown(HybridType type) {
        return switch (type) {
            case CHAINSAW -> 30;
            case CROSSBOW -> 80;
            case WAR -> 100;
            case BLOOD -> 120;
            default -> 60;
        };
    }

    /** Значок способности гибрида: та же рамка, что у контрактов. */
    private static void ability(GuiGraphics graphics, Minecraft mc, String icon, KeyMapping key, int x, int y,
                                int left, int cooldown, int charges) {
        graphics.fill(x - 2, y - 2, x + 18, y + 18, 0xFFB08A3C);
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xE0140A0C);
        graphics.blit(new ResourceLocation(ChainsawManMod.MOD_ID, "textures/gui/ability/" + icon + ".png"),
                x, y, 0F, 0F, 16, 16, 16, 16);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        // При оставшемся заряде значок не затемняется
        if (left > 0 && charges <= 0) {
            int shade = Math.min(16, 16 * left / cooldown);
            graphics.fill(x, y + 16 - shade, x + 16, y + 16, 0xB0000000);
            graphics.drawCenteredString(mc.font, String.valueOf((left + 19) / 20), x + 8, y + 4, 0xFFFFFF);
        }
        if (charges >= 0) {
            graphics.drawString(mc.font, charges + "/2", x + 1, y + 9, 0xFFE070, true);
        }
        graphics.drawCenteredString(mc.font, key.getTranslatedKeyMessage(), x + 8, y - 11, 0xE8D8B0);
        graphics.pose().popPose();
    }

    private static void slot(GuiGraphics graphics, Minecraft mc, PlayerDevilData data, int index,
                             KeyMapping key, int x, int y) {
        graphics.fill(x - 2, y - 2, x + 18, y + 18, 0xFFB08A3C);
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xE0140A0C);
        DevilContract contract = data.contractIn(index);
        if (contract == null && data.hasContract(DevilContract.MASTER_HUNTER)) {
            contract = DevilContract.MASTER_HUNTER;
        }
        if (contract != null) {
            graphics.renderItem(data.contractIn(index) != null
                    ? data.slots().getStackInSlot(index) : data.slots().getStackInSlot(1 - index), x, y);
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200); // поверх значка предмета
        if (contract != null && data.cooldownTicks(contract) > 0) {
            int left = data.cooldownTicks(contract);
            int shade = Math.min(16, 16 * left / contract.cooldown());
            graphics.fill(x, y + 16 - shade, x + 16, y + 16, 0xB0000000);
            graphics.drawCenteredString(mc.font, String.valueOf((left + 19) / 20), x + 8, y + 4, 0xFFFFFF);
        }
        graphics.drawCenteredString(mc.font, key.getTranslatedKeyMessage(), x + 8, y - 11, 0xE8D8B0);
        graphics.pose().popPose();
    }
}
