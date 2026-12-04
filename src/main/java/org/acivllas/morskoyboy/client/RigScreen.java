package org.acivllas.morskoyboy.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.acivllas.morskoyboy.data.RigSystem;
import org.acivllas.morskoyboy.menu.RigMenu;
import org.acivllas.morskoyboy.menu.RigPuzzle;

public final class RigScreen extends AbstractContainerScreen<RigMenu> {
    private static final int LIGHT = 0xffe6eced, MUTED = 0xffacb9bb, BORDER = 0xff596c70;
    private static final int[] COLORS = {0xffef6159, 0xff62a8ff, 0xffeac353, 0xff61c89a, 0xffbe88d8};
    private static final int PIPE_X = 49, PIPE_Y = 43, CELL = 22;
    private int dragging = -1;

    public RigScreen(RigMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = menu.mode == RigMenu.CABINET ? 176 : 190;
        imageHeight = menu.mode == RigMenu.CABINET ? 158 : menu.mode == RigMenu.MONITOR ? 162 : 145;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        super.render(g, mx, my, partial);
        renderTooltip(g, mx, my);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 8, 8, LIGHT, false);
        if (menu.mode == RigMenu.CABINET)
            g.drawString(font, playerInventoryTitle, 8, 61, MUTED, false);
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        g.fill(0, 0, imageWidth, imageHeight, BORDER);
        g.fill(2, 2, imageWidth-2, imageHeight-2, 0xff202a2d);
        g.fill(2, 2, imageWidth-2, 22, 0xff324247);
        switch (menu.mode) {
            case RigMenu.CABINET -> menu.slots.forEach(s -> {
                g.fill(s.x-1, s.y-1, s.x+17, s.y+17, BORDER);
                g.fill(s.x, s.y, s.x+16, s.y+16, 0xff131b1c);
            });
            case RigMenu.MONITOR -> monitor(g);
            case 0 -> wires(g, mx-leftPos, my-topPos);
            case 1 -> engine(g);
            case 2 -> pipes(g);
        }
        g.pose().popPose();
    }

    private void monitor(GuiGraphics g) {
        boolean paused = menu.faults() == 7;
        String time = "%d:%02d".formatted(menu.seconds()/60, menu.seconds()%60);
        if (paused) time += " при полной мощности";
        g.drawString(font, "Запас работы", 9, 30, MUTED, false);
        g.drawString(font, time, 9, 42, LIGHT, false);
        g.drawString(font, paused ? "Пауза до ремонта" : "Скорость добычи  " + menu.speed() + "%", 9, 58, MUTED, false);
        g.drawString(font, "Запас нефти  " + menu.stock() + " б.", 9, 70, MUTED, false);
        var map = org.acivllas.morskoyboy.client.map.MapClientData.oil;
        if (map != null && map.dimension().equals(minecraft.level.dimension().location())) {
            map.markers().stream().filter(m -> m.pos().equals(menu.position())).findFirst().ifPresent(marker ->
                    g.drawString(font, font.plainSubstrByWidth("Владелец  " +
                            (marker.owner().isEmpty() ? "нет" : marker.owner()), imageWidth-18), 9, 82, MUTED, false));
        }
        for (RigSystem sys : RigSystem.values()) {
            int y = 102 + sys.ordinal()*19;
            boolean broken = (menu.faults() & sys.bit()) != 0;
            String status = broken ? "Требуется ремонт" : "В норме";
            g.drawString(font, sys.title, 9, y, LIGHT, false);
            g.drawString(font, status, imageWidth-9-font.width(status), y, broken ? COLORS[0] : COLORS[3], false);
        }
    }

    private static void line(GuiGraphics g, int x, int y, int endX, int endY, int color) {
        int steps = Math.max(1, Math.max(Math.abs(endX-x), Math.abs(endY-y)));
        for (int i = 0; i <= steps; i++) {
            int a = x+(endX-x)*i/steps, b = y+(endY-y)*i/steps;
            g.fill(a-1, b-1, a+2, b+2, color);
        }
    }

    private void wires(GuiGraphics g, int mx, int my) {
        g.drawString(font, "Соедините пары, удерживая ЛКМ", 8, 28, MUTED, false);
        for (int i = 0; i < 5; i++) {
            int y = 48+i*20, color = COLORS[menu.left[i]];
            if ((menu.progress() & (1 << i)) != 0) {
                for (int j = 0; j < 5; j++)
                    if (menu.left[i] == menu.right[j]) line(g, 29, y, 161, 48+j*20, color);
            } else if (dragging == i) {
                line(g, 29, y, Math.max(0, Math.min(imageWidth,mx)), Math.max(0,Math.min(imageHeight,my)), color);
            }
            contact(g, 23, y, menu.left[i]);
            contact(g, 167, y, menu.right[i]);
        }
    }

    private void contact(GuiGraphics g, int x, int y, int color) {
        g.fill(x-9,y-7,x+9,y+8,COLORS[color]);
        g.drawCenteredString(font, String.valueOf(color+1), x, y-4, 0xffffffff);
    }

    private void engine(GuiGraphics g) {
        int remaining = menu.playback();
        g.drawString(font, remaining > 0 ? "Запомните последовательность" :
                "Повторите  " + menu.progress() + "/" + RigMenu.STEPS, 9, 28, MUTED, false);
        int elapsed = RigMenu.STEPS*RigMenu.BEAT - remaining;
        int flash = remaining > 0 && elapsed >= 0 && elapsed%RigMenu.BEAT < 8 ? menu.tile(elapsed/RigMenu.BEAT) : -1;
        for (int i = 0; i < 4; i++) {
            int x = 33+(i%2)*65, y = 46+(i/2)*45;
            g.fill(x,y,x+56,y+35, i == flash ? LIGHT : BORDER);
            g.fill(x+3,y+3,x+53,y+32, COLORS[i]);
            if (i != flash && remaining > 0) g.fill(x+3,y+3,x+53,y+32,0xa0000000);
            g.drawCenteredString(font, String.valueOf(i+1), x+28, y+14, LIGHT);
        }
    }

    private void pipes(GuiGraphics g) {
        g.drawString(font, "Поверните трубы · от А к Б", 8, 28, MUTED, false);
        for (int i = 0; i < 16; i++) {
            int x = PIPE_X+i%4*CELL, y = PIPE_Y+i/4*CELL, cx = x+11, cy = y+11;
            g.fill(x,y,x+CELL-1,y+CELL-1,0xff344449);
            int mask = menu.tile(i);
            g.fill(cx-2,cy-2,cx+3,cy+3,LIGHT);
            if ((mask & 1)!=0) g.fill(cx-2,y,cx+3,cy,LIGHT);
            if ((mask & 2)!=0) g.fill(cx,cy-2,x+CELL,cy+3,LIGHT);
            if ((mask & 4)!=0) g.fill(cx-2,cy,cx+3,y+CELL,LIGHT);
            if ((mask & 8)!=0) g.fill(x,cy-2,cx,cy+3,LIGHT);
        }
        int y = PIPE_Y + RigPuzzle.START/4*CELL + 7;
        g.drawString(font,"А →", PIPE_X-24,y,COLORS[3],false);
        g.drawString(font,"→ Б", PIPE_X+4*CELL+3,y,COLORS[2],false);
    }

    private void action(int n) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, n); }

    private int row(double y) {
        for (int i = 0; i < 5; i++) if (Math.abs(y-(48+i*20)) <= 8) return i;
        return -1;
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        double x = mx-leftPos, y = my-topPos;
        if (button == 0) {
            if (menu.mode == 0 && Math.abs(x-23)<=10 && row(y)>=0 && (menu.progress() & (1<<row(y)))==0) {
                dragging = row(y);
                return true;
            }
            if (menu.mode == 1 && menu.playback()==0) {
                for (int i=0; i<4; i++) {
                    int bx=33+i%2*65, by=46+i/2*45;
                    if (x>=bx && x<bx+56 && y>=by && y<by+35) { action(i); return true; }
                }
            }
            if (menu.mode == 2 && x>=PIPE_X && x<PIPE_X+4*CELL && y>=PIPE_Y && y<PIPE_Y+4*CELL) {
                action((int)(y-PIPE_Y)/CELL*4 + (int)(x-PIPE_X)/CELL);
                return true;
            }
        }
        return super.mouseClicked(mx,my,button);
    }

    @Override public boolean mouseReleased(double mx, double my, int button) {
        if (button == 0 && dragging >= 0) {
            int end = row(my-topPos);
            if (end >= 0 && Math.abs(mx-leftPos-167)<=10) action(dragging*5+end);
            dragging = -1;
            return true;
        }
        return super.mouseReleased(mx,my,button);
    }
}
