package org.acivllas.morskoyboy.client.map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "morskoyboy", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MapClientOverlayEvents {
    private static GameMapRenderer HUD_SIDE_MAP;

    // Отрисовываем выезжающую тактическую карту справа
    @SubscribeEvent
    public static void onRenderOverlayPost(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (MapClientData.isMapOpen || MapClientData.mapTransition > 0) {
            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();
            renderSideMap(event.getGuiGraphics(), mc, width, height, event.getPartialTick());
        }
    }

    private static void renderSideMap(GuiGraphics gui, Minecraft mc, int screenWidth, int screenHeight, float partialTick) {
        if (HUD_SIDE_MAP == null) HUD_SIDE_MAP = new GameMapRenderer();

        // Плавная интерполяция выезда (Lerp)
        float speed = 0.15f;
        float target = MapClientData.isMapOpen ? 1.0f : 0.0f;
        MapClientData.mapTransition = Mth.lerp(speed, MapClientData.mapTransition, target);

        if (!MapClientData.isMapOpen && MapClientData.mapTransition < 0.005f) {
            MapClientData.mapTransition = 0f;
            return;
        }

        int mapSize = (int) ((screenHeight - 60) / 1.3f);
        int topBarHeight = 25;
        int sidePadding = 10;
        int bottomPadding = 5;

        int containerWidth = mapSize + (sidePadding * 2);
        int containerHeight = mapSize + topBarHeight + bottomPadding;

        float hiddenX = (float) screenWidth + 20;
        float visibleX = (float) screenWidth - containerWidth - 10;
        int xPos = (int) Mth.lerp(MapClientData.mapTransition, hiddenX, visibleX);
        int yPos = (screenHeight - containerHeight) / 2;

        // Фон контейнера карты
        gui.fill(xPos, yPos, xPos + containerWidth, yPos + containerHeight, 0xCC000000);
        gui.renderOutline(xPos, yPos, containerWidth, containerHeight, 0xFF445566);

        gui.drawString(mc.font, "TACTICAL MAP", xPos + sidePadding, yPos + 8, 0xFF55FF55, false);

        HUD_SIDE_MAP.init(xPos + sidePadding, yPos + topBarHeight, mapSize);
        HUD_SIDE_MAP.render(gui, -1, -1, partialTick);
    }

    // Обработка клавиши показа карты (удержание)
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (MapKeyBindings.SHOW_MAP_KEY.matches(event.getKey(), event.getScanCode())) {
            if (event.getAction() == GLFW.GLFW_PRESS) {
                MapClientData.isMapOpen = true;
            } else if (event.getAction() == GLFW.GLFW_RELEASE) {
                MapClientData.isMapOpen = false;
            }
        }
    }

    // Зум колесиком мыши во время открытой карты
    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (MapClientData.isMapOpen && mc.screen == null) {
            if (event.getScrollDelta() != 0) {
                MapClientData.zoomMap(event.getScrollDelta());
                event.setCanceled(true);
            }
        }
    }
}