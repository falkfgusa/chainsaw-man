package com.example.chainsawmanmod.client;

import com.example.chainsawmanmod.ChainsawManMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Простое окно справочника: страницы текста из файлов локализации. */
public class BureauGuideScreen extends Screen {
    private static final String KEY = "guide." + ChainsawManMod.MOD_ID + ".";
    private static final int PAGES = 6;
    private static final int WIDTH = 248;
    private static final int HEIGHT = 196;
    private int page;

    private BureauGuideScreen() {
        super(Component.translatable(KEY + "title"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new BureauGuideScreen());
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> page = (page + PAGES - 1) % PAGES)
                .bounds(left + 8, top + HEIGHT - 24, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> page = (page + 1) % PAGES)
                .bounds(left + WIDTH - 28, top + HEIGHT - 24, 20, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        graphics.fill(left - 2, top - 2, left + WIDTH + 2, top + HEIGHT + 2, 0xFF3A2A1C);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xFFEFE3C4);
        graphics.drawString(font, Component.translatable(KEY + "page" + page + ".title"),
                left + 10, top + 8, 0x7A1018, false);
        int y = top + 24;
        for (FormattedCharSequence line : font.split(Component.translatable(KEY + "page" + page), WIDTH - 20)) {
            graphics.drawString(font, line, left + 10, y, 0x2A2018, false);
            y += 10;
        }
        graphics.drawString(font, (page + 1) + "/" + PAGES, left + WIDTH / 2 - 8, top + HEIGHT - 18, 0x2A2018, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
