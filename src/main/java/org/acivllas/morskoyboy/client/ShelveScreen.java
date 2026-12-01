// ==========================================
// FILE: ShelveScreen.java
// PATH: src/main/java/org/acivllas/morskoyboy/client/ShelveScreen.java
// ==========================================
package org.acivllas.morskoyboy.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.menu.ShelveMenu;
import org.acivllas.morskoyboy.network.ServerboundTakeKitPacket;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShelveScreen extends AbstractContainerScreen<ShelveMenu> {
    private static final ResourceLocation BG = new ResourceLocation(MorskoyBoy.MODID, "textures/gui/shelve_bg.png");

    private static final Map<String, Integer> cachedCounts = new HashMap<>();
    private static final Map<String, Long> cachedCooldowns = new HashMap<>();

    private String activeCategory = "weapons";
    private int scrollOffset = 0;

    public ShelveScreen(ShelveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = 200;
    }

    public static void updateCachedKitData(String kitId, int count, long cooldown) {
        cachedCounts.put(kitId, count);
        cachedCooldowns.put(kitId, cooldown);
    }

    private List<ModConfigManager.KitDefinition> getFilteredKits() {
        String playerTeam = "";
        if (this.minecraft != null && this.minecraft.player != null) {
            net.minecraft.world.scores.PlayerTeam team = this.minecraft.player.getScoreboard().getPlayersTeam(this.minecraft.player.getScoreboardName());
            if (team != null) {
                playerTeam = team.getName().toLowerCase();
            }
        }
        final String finalTeam = playerTeam;
        return ModConfigManager.kitDefinitions.stream()
                .filter(k -> k.category.equals(activeCategory) || (activeCategory.equals("throwing") && k.category.equals("ammo_tech")))
                .filter(k -> k.team == null || k.team.equalsIgnoreCase("all") || k.team.equalsIgnoreCase(finalTeam))
                .toList();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int tabX = this.leftPos + 10;
            int tabY = this.topPos + 20;
            if (mouseX >= tabX && mouseX <= tabX + 50 && mouseY >= tabY && mouseY <= tabY + 15) {
                activeCategory = "weapons";
                scrollOffset = 0;
                return true;
            }
            if (mouseX >= tabX + 55 && mouseX <= tabX + 105 && mouseY >= tabY && mouseY <= tabY + 15) {
                activeCategory = "ammo";
                scrollOffset = 0;
                return true;
            }
            if (mouseX >= tabX + 110 && mouseX <= tabX + 160 && mouseY >= tabY && mouseY <= tabY + 15) {
                activeCategory = "throwing";
                scrollOffset = 0;
                return true;
            }
            if (mouseX >= tabX + 165 && mouseX <= tabX + 215 && mouseY >= tabY && mouseY <= tabY + 15) {
                activeCategory = "misc";
                scrollOffset = 0;
                return true;
            }

            List<ModConfigManager.KitDefinition> list = getFilteredKits();
            int startY = this.topPos + 45;
            for (int i = 0; i < Math.min(3, list.size() - scrollOffset); i++) {
                int idx = scrollOffset + i;
                if (idx >= list.size()) break;

                ModConfigManager.KitDefinition kit = list.get(idx);
                int rowY = startY + (i * 45);

                int btnX = this.leftPos + 180;
                int btnY = rowY + 15;
                if (mouseX >= btnX && mouseX <= btnX + 60 && mouseY >= btnY && mouseY <= btnY + 15) {
                    MorskoyBoy.CHANNEL.sendToServer(new ServerboundTakeKitPacket(kit.id));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (delta > 0) {
            scrollOffset = Math.max(0, scrollOffset - 1);
        } else if (delta < 0) {
            scrollOffset = Math.min(Math.max(0, getFilteredKits().size() - 3), scrollOffset + 1);
        }
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, BG);
        graphics.blit(BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

        // Вкладка "Метательное" переименована в "Снаряды"
        drawCategoryTab(graphics, "Оружие", "weapons", 10, 20);
        drawCategoryTab(graphics, "Патроны", "ammo", 65, 20);
        drawCategoryTab(graphics, "Снаряды", "throwing", 120, 20);
        drawCategoryTab(graphics, "Прочее", "misc", 175, 20);

        List<ModConfigManager.KitDefinition> list = getFilteredKits();
        int startX = this.leftPos + 15;
        int startY = this.topPos + 45;

        for (int i = 0; i < Math.min(3, list.size() - scrollOffset); i++) {
            int idx = scrollOffset + i;
            if (idx >= list.size()) break;

            ModConfigManager.KitDefinition kit = list.get(idx);
            int rowY = startY + (i * 45);

            graphics.fill(startX, rowY, startX + 226, rowY + 40, 0x44FFFFFF);

            graphics.drawString(this.font, kit.name, startX + 10, rowY + 6, 0xFFFFFF);

            int count = cachedCounts.getOrDefault(kit.id, 0);
            graphics.drawString(this.font, "Доступно: " + count + " шт.", startX + 10, rowY + 18, 0x00FF00);

            long cd = cachedCooldowns.getOrDefault(kit.id, 0L);
            if (cd > 0) {
                graphics.drawString(this.font, "КД: " + (cd / 20) + " сек.", startX + 10, rowY + 28, 0xFF0000);
            } else {
                graphics.drawString(this.font, "Готов к выдаче", startX + 10, rowY + 28, 0x00FFFF);
            }

            int btnX = startX + 165;
            int btnY = rowY + 15;
            boolean canTake = count > 0 && cd <= 0;
            graphics.fill(btnX, btnY, btnX + 55, btnY + 15, canTake ? 0xFF00AA00 : 0xFF555555);
            graphics.drawString(this.font, "ВЗЯТЬ", btnX + 12, btnY + 4, 0xFFFFFF);
        }
    }

    private void drawCategoryTab(GuiGraphics graphics, String label, String category, int x, int y) {
        int absX = this.leftPos + x;
        int absY = this.topPos + y;
        boolean isSelected = activeCategory.equals(category);
        graphics.fill(absX, absY, absX + 50, absY + 15, isSelected ? 0xFF00AA00 : 0xFF2D2D35);
        graphics.drawCenteredString(this.font, label, absX + 25, absY + 4, 0xFFFFFF);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {}
}