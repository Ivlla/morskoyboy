package org.acivllas.morskoyboy.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.ServerboundSelectRadioChannelPacket;

public class RadioChannelScreen extends Screen {
    public RadioChannelScreen() { super(Component.literal("Выбор радиоканала")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 105;
        int top = this.height / 2 - 85;
        addChannel(left, top, "Общий канал", "team");
        addChannel(left, top + 24, "Капитан", "captain");
        addChannel(left, top + 48, "Пилоты", "pilot");
        addChannel(left, top + 72, "Десант", "paratrooper");
        addChannel(left, top + 96, "Матросы", "sailor");
        addChannel(left, top + 120, "Командир десанта", "commander_paratrooper");
        addChannel(left, top + 144, "Командир матросов", "commander_sailor");
    }

    private void addChannel(int x, int y, String label, String id) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> {
            MorskoyBoy.CHANNEL.sendToServer(new ServerboundSelectRadioChannelPacket(id));
            onClose();
        }).bounds(x, y, 210, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 108, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}