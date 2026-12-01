package org.acivllas.morskoyboy.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.ServerboundChooseRolePacket;

public class RoleSelectionScreen extends Screen {
    private final int pilotCount;
    private final int sailorCount;

    public RoleSelectionScreen(int pilotCount, int sailorCount) {
        super(Component.literal("Выбор роли для режима SeaBattle"));
        this.pilotCount = pilotCount;
        this.sailorCount = sailorCount;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.width / 2 - 80;
        int y = this.height / 2 - 40;

        // Кнопка Пилота
        Component pilotLabel = Component.literal("Пилот (" + pilotCount + "/5)");
        Button pilotBtn = Button.builder(pilotLabel, b -> {
            MorskoyBoy.CHANNEL.sendToServer(new ServerboundChooseRolePacket("pilot"));
            this.onClose();
        }).bounds(x, y, 160, 20).build();
        pilotBtn.active = pilotCount < 5;
        this.addRenderableWidget(pilotBtn);

        // Кнопка Матроса
        Component sailorLabel = Component.literal("Матрос (" + sailorCount + "/5)");
        Button sailorBtn = Button.builder(sailorLabel, b -> {
            MorskoyBoy.CHANNEL.sendToServer(new ServerboundChooseRolePacket("sailor"));
            this.onClose();
        }).bounds(x, y + 25, 160, 20).build();
        sailorBtn.active = sailorCount < 5;
        this.addRenderableWidget(sailorBtn);

        // Кнопка Десантника
        Button paratrooperBtn = Button.builder(Component.literal("Десантник (Без лимита)"), b -> {
            MorskoyBoy.CHANNEL.sendToServer(new ServerboundChooseRolePacket("paratrooper"));
            this.onClose();
        }).bounds(x, y + 50, 160, 20).build();
        this.addRenderableWidget(paratrooperBtn);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // Запрещаем закрывать меню через кнопку ESC для принудительного выбора роли
    }
}