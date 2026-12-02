package org.acivllas.morskoyboy.client.map;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.map.MapPlayerDTO;
import org.acivllas.morskoyboy.data.OilFields;

import java.util.HashMap;
import java.util.Map;

public class GameMapRenderer {
    private static final Map<String, ResourceLocation> MAP_TEXTURES_CACHE = new HashMap<>();
    private static final ResourceLocation MAP_GRID = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/map_grid.png");
    private static final ResourceLocation ICON_SELF = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/map_icons/player_self.png");
    private static final ResourceLocation ICON_ALLY = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/map_icons/player_circle.png");

    private static final ResourceLocation OIL_ZONE = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/map_icons/oil_zone.png");

    private int mapX, mapY, mapSize;
    private double mapPanX = 0;
    private double mapPanZ = 0;
    private boolean isDragging = false;
    private double lastMouseX = 0;
    private double lastMouseY = 0;

    public void init(int x, int y, int size) {
        this.mapX = x;
        this.mapY = y;
        this.mapSize = size;
    }

    private ResourceLocation getMapTexture() {
        String img = MapClientData.currentMapImage != null && !MapClientData.currentMapImage.isEmpty()
                ? MapClientData.currentMapImage : "map1";
        return MAP_TEXTURES_CACHE.computeIfAbsent(img, k ->
                new ResourceLocation(MorskoyBoy.MODID, "textures/gui/maps/" + k + ".png"));
    }

    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        double scale = MapClientData.mapScale;
        double camX = player.getX() + mapPanX;
        double camZ = player.getZ() + mapPanZ;

        // Фон карты
        gui.fillGradient(mapX, mapY, mapX + mapSize, mapY + mapSize, 0xFF151D28, 0xFF0A0E14);

        // Ограничение области отрисовки
        gui.enableScissor(mapX, mapY, mapX + mapSize, mapY + mapSize);

        PoseStack pose = gui.pose();
        pose.pushPose();

        pose.translate(mapX + mapSize / 2.0, mapY + mapSize / 2.0, 0);
        float zoom = 1.0f / (float) scale;
        pose.scale(zoom, zoom, 1.0f);

        int worldSize = MapClientData.mapSizeBlocks;
        float drawX = (float) (MapClientData.mapCenterX - (worldSize / 2.0) - camX);
        float drawY = (float) (MapClientData.mapCenterZ - (worldSize / 2.0) - camZ);

        // 1. Отрисовка текстуры карты (адаптировано под 4K / 4096px)
        ResourceLocation mapTex = getMapTexture();
        RenderSystem.setShaderTexture(0, mapTex);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        pose.translate(drawX, drawY, 0);
        gui.blit(mapTex, 0, 0, worldSize, worldSize, 0, 0, 4096, 4096, 4096, 4096);

        // 2. Сетка
        RenderSystem.setShaderTexture(0, MAP_GRID);
        gui.blit(MAP_GRID, 0, 0, worldSize, worldSize, 0, 0, 4096, 4096, 4096, 4096);

        pose.popPose();

        // 3. Отрисовка союзных игроков и себя
        var oil = MapClientData.oil;
        if (oil != null && oil.dimension().equals(player.level().dimension().location())) {
            for (var m : oil.markers()) {
                float cx = (float) (mapX + mapSize / 2.0 + (m.pos().getX() + 0.5 - camX) / scale);
                float cy = (float) (mapY + mapSize / 2.0 + (m.pos().getZ() + 0.5 - camZ) / scale);
                float radius = (float) (m.radius() / scale);
                if (cx + radius < mapX || cy + radius < mapY ||
                        cx - radius > mapX + mapSize || cy - radius > mapY + mapSize) continue;

                boolean capturing = !m.challenger().isEmpty();
                float opacity = capturing ? 0.7f + 0.3f * (float) Math.cos(
                        ((player.level().getGameTime() % 20) + partialTick) * Math.PI / 10) : 1f;
                int color = teamColor(player, capturing ? m.challenger() : m.owner());
                pose.pushPose();
                pose.translate(cx, cy, 1);
                pose.scale(radius / 64f, radius / 64f, 1);
                // Text drawn for the previous marker can change the blend state.
                gui.flush();
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.setShaderColor(((color >> 16) & 255) / 255f,
                        ((color >> 8) & 255) / 255f, (color & 255) / 255f, opacity);
                gui.blit(OIL_ZONE, -64, -64, 0, 0, 128, 128, 128, 128);
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                pose.popPose();
                int x = Math.round(cx);

                // При отдалении камеры подписи уменьшаются вместе с масштабом карты,
                // чтобы не перекрывать острова и соседние вышки.
                float labelScale = net.minecraft.util.Mth.clamp(8.0f / (float) scale, 0.35f, 0.8f);
                boolean owned = !m.owner().isEmpty();
                String owner = owned ? ownerLabel(player, m.owner()) : "Нейтральная";
                String label = (m.central() ? "Центральная" : "Боковая") + " · " + owner;
                int labelColor = owned ? 0xffeef3f6 : color;
                drawScaledCenteredString(gui, mc, label, x, Math.round(cy - radius) - 8, labelColor, labelScale);

                String status = !m.active() ? "Отключена" : m.contested() ? "Захват оспаривается"
                        : m.seconds() == 0 ? "" : "Захват: " + ownerLabel(player, m.challenger()) + " "
                        + m.seconds() + "/" + OilFields.CAPTURE_SECONDS;
                float detailScale = Math.max(0.3f, labelScale * 0.85f);
                int detailY = Math.round(cy + radius) + 2;
                if (!status.isEmpty()) {
                    drawScaledCenteredString(gui, mc, status, x, detailY, 0xffffbb55, detailScale);
                    detailY += Math.round(mc.font.lineHeight * detailScale) + 2;
                }
                int secondsLeft = m.fuseSecondsLeft();
                if (secondsLeft > 0) {
                    int seconds = secondsLeft % 60;
                    String timer = "Предохранитель: " + secondsLeft / 60 + ":" + (seconds < 10 ? "0" : "") + seconds;
                    drawScaledCenteredString(gui, mc, timer, x, detailY, 0xffffdc94, detailScale);
                    detailY += Math.round(mc.font.lineHeight * detailScale) + 2;
                }
                if (m.stock() >= 0) {
                    drawScaledCenteredString(gui, mc, "Баррелей: " + m.stock(), x, detailY, 0xffe0e8ec, detailScale);
                }
            }
        }
        renderPlayers(gui, mc, player, camX, camZ, scale);

        gui.disableScissor();
    }

    private static String ownerLabel(LocalPlayer player, String name) {
        var team = player.level().getScoreboard().getPlayerTeam(name);
        if (team != null && !team.getDisplayName().getString().equalsIgnoreCase(name)) {
            return team.getDisplayName().getString();
        }
        return switch (name.toLowerCase(java.util.Locale.ROOT)) {
            case "red" -> "Красные";
            case "blue" -> "Синие";
            case "purple" -> "Фиолетовые";
            case "yellow" -> "Жёлтые";
            default -> name;
        };
    }

    private static int teamColor(LocalPlayer player, String name) {
        var team = player.level().getScoreboard().getPlayerTeam(name);
        if (team != null && team.getColor().getColor() != null) {
            return 0xff000000 | team.getColor().getColor();
        }
        return switch (name.toLowerCase(java.util.Locale.ROOT)) {
            case "red" -> 0xffff6666;
            case "blue" -> 0xff6699ff;
            case "purple" -> 0xffce84ff;
            case "yellow" -> 0xffffdc55;
            default -> 0xffdddddd;
        };
    }

    private static void drawScaledCenteredString(GuiGraphics gui, Minecraft mc, String text,
                                                  int x, int y, int color, float scale) {
        gui.pose().pushPose();
        gui.pose().translate(x, y, 250);
        gui.pose().scale(scale, scale, 1.0f);
        gui.drawCenteredString(mc.font, text, 0, 0, color);
        gui.pose().popPose();
    }

    private static float[] getRoleColor(MapPlayerDTO p) {
        if (p.isCaptain) {
            return new float[]{1.0f, 0.85f, 0.0f}; // Желтый (Капитан)
        }
        if (p.role != null) {
            switch (p.role.toLowerCase()) {
                case "pilot":
                    return new float[]{0.0f, 0.9f, 0.85f}; // Бирюзовый (Пилот)
                case "sailor":
                    return new float[]{0.75f, 0.2f, 0.95f}; // Фиолетовый (Матрос)
                case "paratrooper":
                    return new float[]{0.2f, 0.45f, 1.0f}; // Синий (Десант)
            }
        }
        return new float[]{0.8f, 0.8f, 0.8f}; // По умолчанию
    }

    private void renderPlayers(GuiGraphics gui, Minecraft mc, LocalPlayer self, double camX, double camZ, double bpp) {
        String selfTeam = self.getTeam() != null ? self.getTeam().getName().toLowerCase().trim() : "";

        // Плавное динамическое масштабирование иконок
        float iconScale = (float) Math.max(0.40, Math.min(1.0, Math.pow(4.0 / bpp, 0.35)));

        // Показывать ники только при удержании Shift
        boolean showNames = Screen.hasShiftDown();

        // 1. Другие игроки (союзники)
        for (MapPlayerDTO p : MapClientData.MAP_PLAYERS.values()) {
            if (p.uuid.equals(self.getUUID())) continue;

            if (!self.isCreative() && !self.isSpectator()) {
                if (selfTeam.isEmpty() || !p.team.equalsIgnoreCase(selfTeam)) {
                    continue;
                }
            }

            double dx = (p.x - camX) / bpp;
            double dy = (p.z - camZ) / bpp;
            int screenX = (int) (mapX + (mapSize / 2.0) + dx);
            int screenY = (int) (mapY + (mapSize / 2.0) + dy);

            if (!isPointInside(screenX, screenY)) continue;

            gui.pose().pushPose();
            gui.pose().translate(screenX, screenY, 100);
            gui.pose().scale(iconScale, iconScale, 1.0f);

            // Желтый ободок для командира
            if (p.isCommander) {
                RenderSystem.setShaderColor(1.0f, 0.85f, 0.0f, 1.0f);
                gui.blit(ICON_ALLY, -4, -4, 8, 8, 0, 0, 16, 16, 16, 16);
            }

            // Кружок цвета роли
            float[] color = getRoleColor(p);
            RenderSystem.setShaderColor(color[0], color[1], color[2], 1.0f);
            gui.blit(ICON_ALLY, -2, -2, 5, 5, 0, 0, 16, 16, 16, 16);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

            // Имя игрока (по Shift)
            if (showNames) {
                gui.pose().pushPose();
                gui.pose().translate(0, -9, 0);
                gui.pose().scale(0.65f, 0.65f, 1.0f);
                gui.drawCenteredString(mc.font, p.name, 0, 0, 0xFFFFFFFF);
                gui.pose().popPose();
            }

            gui.pose().popPose();
        }

        // 2. Сам игрок (стрелочка)
        double myDx = (self.getX() - camX) / bpp;
        double myDy = (self.getZ() - camZ) / bpp;
        int mySx = (int) (mapX + (mapSize / 2.0) + myDx);
        int mySy = (int) (mapY + (mapSize / 2.0) + myDy);

        if (isPointInside(mySx, mySy)) {
            MapPlayerDTO selfDto = MapClientData.MAP_PLAYERS.get(self.getUUID());
            float[] selfColor = selfDto != null ? getRoleColor(selfDto) : new float[]{1.0f, 0.85f, 0.0f};
            boolean selfCommander = selfDto != null && selfDto.isCommander;

            gui.pose().pushPose();
            gui.pose().translate(mySx, mySy, 200);
            gui.pose().scale(iconScale, iconScale, 1.0f);

            // Желтый ободок для командира
            if (selfCommander) {
                RenderSystem.setShaderColor(1.0f, 0.85f, 0.0f, 1.0f);
                gui.blit(ICON_ALLY, -5, -5, 10, 10, 0, 0, 16, 16, 16, 16);
            }

            gui.pose().mulPose(Axis.ZP.rotationDegrees(self.getYRot() + 180.0f));

            RenderSystem.setShaderColor(selfColor[0], selfColor[1], selfColor[2], 1.0f);
            gui.blit(ICON_SELF, -4, -4, 8, 8, 0, 0, 16, 16, 16, 16);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

            gui.pose().popPose();
        }
    }

    private boolean isPointInside(int x, int y) {
        return x >= mapX && x <= mapX + mapSize && y >= mapY && y <= mapY + mapSize;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (isPointInside((int) mouseX, (int) mouseY)) {
            MapClientData.zoomMap(delta);
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (isDragging && button == 0) {
            mapPanX -= (mouseX - lastMouseX) * MapClientData.mapScale;
            mapPanZ -= (mouseY - lastMouseY) * MapClientData.mapScale;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return false;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isPointInside((int) mouseX, (int) mouseY) && button == 0) {
            isDragging = true;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return false;
    }

    public void mouseReleased(int button) {
        if (button == 0) isDragging = false;
    }
}