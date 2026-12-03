package org.acivllas.morskoyboy.client.map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.OilPointBlock;
import org.acivllas.morskoyboy.data.OilFields;
import org.acivllas.morskoyboy.network.map.OilSettingsPacket;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MorskoyBoy.MODID, value = Dist.CLIENT)
public class OilSettingsScreen extends Screen {
    private final OilSettingsPacket.Open settings;
    private EditBox radius, rate, rigId;
    private Button save;

    private OilSettingsScreen(OilSettingsPacket.Open settings) {
        super(Component.literal("Настройки нефтяной точки"));
        this.settings = settings;
    }

    @SubscribeEvent
    public static void onMiddleClick(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_MIDDLE || event.getAction() != GLFW.GLFW_PRESS) return;
        var mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null || !mc.player.isCreative()
                || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        var level = mc.player.level();
        if (!(level.getBlockState(hit.getBlockPos()).getBlock() instanceof OilPointBlock)) return;
        event.setCanceled(true);
        MorskoyBoy.CHANNEL.sendToServer(new OilSettingsPacket(level.dimension().location(), hit.getBlockPos(), false, 0, 0, 0, false));
    }

    public static void open(OilSettingsPacket.Open settings) {
        var mc = Minecraft.getInstance();
        if (mc.screen == null && mc.player != null && mc.player.isCreative()
                && mc.player.level().dimension().location().equals(settings.dimension())) {
            mc.setScreen(new OilSettingsScreen(settings));
        }
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = formY();
        String oldId = rigId == null ? Integer.toString(settings.rigId()) : rigId.getValue();
        rigId = addRenderableWidget(new EditBox(font, x, y, 200, 20, Component.literal("ID вышки")));
        rigId.setMaxLength(10);
        rigId.setValue(oldId);
        if (!settings.station()) {
            String oldRadius = radius == null ? Integer.toString(settings.radius()) : radius.getValue();
            String oldRate = rate == null ? Double.toString(settings.rate()) : rate.getValue();
            radius = addRenderableWidget(new EditBox(font, x, y + 38, 200, 20, Component.literal("Радиус захвата")));
            rate = addRenderableWidget(new EditBox(font, x, y + 76, 200, 20, Component.literal("Баррелей в минуту")));
            radius.setValue(oldRadius);
            rate.setValue(oldRate);
        }
        int buttonsY = y + (settings.station() ? 30 : 106);
        save = addRenderableWidget(Button.builder(Component.literal("Сохранить"), button -> {
            MorskoyBoy.CHANNEL.sendToServer(new OilSettingsPacket(settings.dimension(), settings.pos(), true,
                    settings.station() ? 0 : Integer.parseInt(radius.getValue()), settings.station() ? 0 : parseRate(),
                    Integer.parseInt(rigId.getValue()), settings.station()));
            onClose();
        }).bounds(x, buttonsY, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Отмена"), button -> onClose())
                .bounds(x + 102, buttonsY, 98, 20).build());
        rigId.setResponder(value -> validate());
        if (!settings.station()) {
            radius.setResponder(value -> validate());
            rate.setResponder(value -> validate());
        }
        validate();
    }

    private int formY() {
        return height / 2 - (settings.station() ? 10 : 48);
    }

    private double parseRate() {
        return Double.parseDouble(rate.getValue().replace(',', '.'));
    }

    private void validate() {
        try {
            save.active = Integer.parseInt(rigId.getValue()) >= 0 && (settings.station()
                    || OilFields.validSettings(Integer.parseInt(radius.getValue()), parseRate()));
        } catch (NumberFormatException ignored) {
            save.active = false;
        }
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        int x = width / 2 - 100, y = formY();
        gui.fill(x - 10, y - 40, x + 210, y + (settings.station() ? 58 : 134), 0xf018232d);
        gui.drawCenteredString(font, title, width / 2, y - 32, 0xffc7e9f4);
        gui.drawString(font, "ID вышки (0 — без привязки)", x, y - 12, 0xffffffff);
        if (!settings.station()) {
            gui.drawString(font, "Радиус захвата (1–512 блоков)", x, y + 26, 0xffffffff);
            gui.drawString(font, "Баррелей в минуту (0,1–60)", x, y + 64, 0xffffffff);
        }
        super.render(gui, mouseX, mouseY, partialTick);
    }
}
