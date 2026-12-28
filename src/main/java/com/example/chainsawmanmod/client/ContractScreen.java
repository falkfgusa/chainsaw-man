package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import com.example.chainsawmanmod.capability.DevilContract;
import com.example.chainsawmanmod.capability.ModCapabilities;
import com.example.chainsawmanmod.capability.PlayerDevilData;
import com.example.chainsawmanmod.menu.ContractMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Компактное окно «Слоты Контрактов», рисуется без текстуры. */
public class ContractScreen extends AbstractContainerScreen<ContractMenu> {
    public ContractScreen(ContractMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x - 1, y - 1, x + imageWidth + 1, y + imageHeight + 1, 0xFF120608);
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF2B2024);
        graphics.fill(x + 4, y + 16, x + imageWidth - 4, y + 66, 0xFF1B1215);
        for (Slot slot : menu.slots) {
            boolean contract = slot.y == ContractMenu.SLOT_Y
                    && (slot.x == ContractMenu.SLOT_1_X || slot.x == ContractMenu.SLOT_2_X);
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17,
                    contract ? 0xFFB08A3C : 0xFF100A0C);
            graphics.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xFF5A4A4E);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xE8D8B0, false);
        graphics.drawCenteredString(font, ModKeyMappings.SLOT_1.getTranslatedKeyMessage(),
                ContractMenu.SLOT_1_X + 8, 51, 0xFFFFFF);
        graphics.drawCenteredString(font, ModKeyMappings.SLOT_2.getTranslatedKeyMessage(),
                ContractMenu.SLOT_2_X + 8, 51, 0xFFFFFF);

        PlayerDevilData data = minecraft.player.getCapability(ModCapabilities.PLAYER_DEVIL_DATA).orElse(null);
        if (data == null) {
            return;
        }
        String prefix = "container." + ChainsawManMod.MOD_ID + ".";
        if (data.isHybrid()) {
            graphics.drawCenteredString(font, Component.translatable(prefix + "locked"),
                    imageWidth / 2, 70, 0xFF5555);
        } else if (data.hasContract(DevilContract.MASTER_HUNTER)) {
            graphics.drawCenteredString(font, Component.translatable(prefix + "both_slots"),
                    imageWidth / 2, 70, 0xE8C060);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeyMappings.SLOTS.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
