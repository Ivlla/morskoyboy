package org.acivllas.morskoyboy.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.ServerboundSelectRadioChannelPacket;

public class RadioChannelScreen extends Screen {
    private final java.util.List<String> channels;

    public RadioChannelScreen(java.util.List<String> channels) {
        super(Component.literal("Выбор радиоканала"));
        this.channels = channels;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 105;
        int top = (height - channels.size() * 24) / 2;
        for (String channel : channels) {
            addChannel(left, top, org.acivllas.morskoyboy.item.RadioChannels.label(channel), channel);
            top += 24;
        }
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
        graphics.drawCenteredString(font, title, width / 2, (height - channels.size() * 24) / 2 - 20, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}