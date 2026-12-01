package org.acivllas.morskoyboy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class FlagsHudOverlay {
    public static int redFlagsCount = 0;
    public static int blueFlagsCount = 0;
    public static boolean isGameStarted = false;\n    private static boolean visible = false;\n    public static void setVisible(boolean value) { visible = value; }

    public static final IGuiOverlay HUD = (gui, guiGraphics, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || !visible) return;

        int centerX = width / 2;

        int boxWidth = 42;
        int boxHeight = 12;
        // Перенесено в верхнюю часть экрана (над боссбарами)
        int topY = 6;
        int gap = 6;

        int dotSize = 4;
        int dotSpacing = 12;
        int dotOffsetLeft = 7;
        int dotOffsetTop = 4;

        // 1. Блок Красной команды
        int redBoxX = centerX - boxWidth - gap;
        drawBorderedBox(guiGraphics, redBoxX, topY, boxWidth, boxHeight, 0x66000000, 0xAAFF2222);

        for (int i = 0; i < 3; i++) {
            int dotX = redBoxX + dotOffsetLeft + (i * dotSpacing);
            int dotY = topY + dotOffsetTop;
            int color = (i < redFlagsCount) ? 0xFFFF2222 : 0x66444444;
            guiGraphics.fill(dotX, dotY, dotX + dotSize, dotY + dotSize, color);
        }

        // 2. Блок Синей команды
        int blueBoxX = centerX + gap;
        drawBorderedBox(guiGraphics, blueBoxX, topY, boxWidth, boxHeight, 0x66000000, 0xAA2266FF);

        for (int i = 0; i < 3; i++) {
            int dotX = blueBoxX + dotOffsetLeft + (i * dotSpacing);
            int dotY = topY + dotOffsetTop;
            int color = (i < blueFlagsCount) ? 0xFF2288FF : 0x66444444;
            guiGraphics.fill(dotX, dotY, dotX + dotSize, dotY + dotSize, color);
        }
    };

    private static void drawBorderedBox(GuiGraphics graphics, int x, int y, int w, int h, int bgCol, int borderCol) {
        graphics.fill(x, y, x + w, y + h, bgCol);
        graphics.fill(x, y, x + w, y + 1, borderCol);
        graphics.fill(x, y + h - 1, x + w, y + h, borderCol);
        graphics.fill(x, y, x + 1, y + h, borderCol);
        graphics.fill(x + w - 1, y, x + w, y + h, borderCol);
    }
}