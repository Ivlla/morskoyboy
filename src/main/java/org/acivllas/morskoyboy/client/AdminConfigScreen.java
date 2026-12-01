package org.acivllas.morskoyboy.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.menu.AdminConfigMenu;
import org.acivllas.morskoyboy.network.ServerboundAdminConfigPacket;

public class AdminConfigScreen extends AbstractContainerScreen<AdminConfigMenu> {
    private EditBox id, name, price, category, extra, entries, value2, value3, value4;
    private String section = "market";

    public AdminConfigScreen(AdminConfigMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 350;
        this.imageHeight = 220;
    }

    @Override protected void init() {
        super.init();
        int x = leftPos + 12, y = topPos + 34;
        addRenderableWidget(Button.builder(Component.literal("Магазин"), b -> setSection("market")).bounds(x, topPos + 8, 62, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Киты"), b -> setSection("kit")).bounds(x + 65, topPos + 8, 62, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Ресурсы"), b -> setSection("ore")).bounds(x + 130, topPos + 8, 62, 20).build());
        addRenderableWidget(Button.builder(Component.literal("События"), b -> setSection("events")).bounds(x + 195, topPos + 8, 62, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Роли"), b -> setSection("role")).bounds(x + 260, topPos + 8, 62, 20).build());

        id = field(x, y, 150, "ID (например, supply_box)");
        name = field(x + 158, y, 178, "Название");
        price = field(x, y + 34, 100, "Цена / интервал");
        category = field(x + 108, y + 34, 100, "Категория");
        extra = field(x + 216, y + 34, 120, "ID блока");
        entries = field(x, y + 68, 324, "Для китов: minecraft:bread:16,minecraft:arrow:64");
        value2 = field(x, y + 102, 100, "КД / снабжение");
        value3 = field(x + 108, y + 102, 100, "Дым (сек)");
        value4 = field(x + 216, y + 102, 120, "Сундук (мин)");

        addRenderableWidget(Button.builder(Component.literal("Сохранить"), b -> save())
                .bounds(x, topPos + 180, 105, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Удалить"), b -> deleteEntry())
                .bounds(x + 111, topPos + 180, 85, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(x + 202, topPos + 180, 90, 24).build());
        setSection("market");
    }

    private EditBox field(int x, int y, int width, String hint) {
        EditBox box = new EditBox(font, x, y, width, 20, Component.literal(hint));
        box.setHint(Component.literal(hint));
        addRenderableWidget(box);
        return box;
    }

    private void setSection(String value) {
        section = value;
        if (id == null) return;
        price.setVisible(true);
        value3.setVisible(false);
        value4.setVisible(false);
        id.setVisible(!"events".equals(section));
        name.setVisible("market".equals(section) || "kit".equals(section) || "role".equals(section));
        price.setVisible(true);
        category.setVisible("market".equals(section) || "kit".equals(section));
        extra.setVisible("market".equals(section) || "role".equals(section));
        entries.setVisible("kit".equals(section) || "role".equals(section) || "events".equals(section));
        value2.setVisible("kit".equals(section) || "events".equals(section));
        value3.setVisible("events".equals(section));
        value4.setVisible("events".equals(section));
        if ("role".equals(section)) {
            id.setHint(Component.literal("Роль: pilot/sailor/captain"));
            name.setHint(Component.literal("Команда: all/red/blue"));
            extra.setHint(Component.literal("Броня: minecraft:iron_helmet,..."));
            entries.setHint(Component.literal("Предметы: minecraft:bread:16,..."));
            price.setVisible(false); category.setVisible(false); value2.setVisible(false); value3.setVisible(false); value4.setVisible(false);
        } else if ("events".equals(section)) {
            id.setValue(""); name.setValue(""); category.setValue(""); extra.setValue(""); entries.setValue("");
            price.setHint(Component.literal("Извержение (мин)"));
            value2.setHint(Component.literal("Снабжение (мин)"));
        } else if ("ore".equals(section)) {
            name.setVisible(false); category.setVisible(false); extra.setVisible(false); entries.setVisible(false);
            value2.setVisible(false); value3.setVisible(false); value4.setVisible(false);
            price.setHint(Component.literal("Цена продажи"));
        } else {
            price.setHint(Component.literal("Цена"));
            value2.setHint(Component.literal("КД (сек)"));
        }
    }

    private void save() {
        try {
            int p = parse(price.getValue(), 0);
            int v2 = parse(value2.getValue(), 0), v3 = parse(value3.getValue(), 0), v4 = parse(value4.getValue(), 0);
            MorskoyBoy.CHANNEL.sendToServer(new ServerboundAdminConfigPacket(section, id.getValue(), name.getValue(),
                    p, category.getValue(), extra.getValue(), entries.getValue(), v2, v3, v4));
        } catch (NumberFormatException exception) {
            minecraft.player.displayClientMessage(Component.literal("§cЧисла введены неверно."), true);
        }
    }

    private void deleteEntry() {
        if (section.equals("events")) return;
        String team = name == null ? "" : name.getValue();
        MorskoyBoy.CHANNEL.sendToServer(new ServerboundAdminConfigPacket("delete_" + section, id.getValue(),
                team, 0, "", "", "", 0, 0, 0));
    }

    private int parse(String value, int fallback) { return value.isBlank() ? fallback : Integer.parseInt(value); }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xEE151A22);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + 30, 0xFF263746);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, "ПАНЕЛЬ УПРАВЛЕНИЯ СЕРВЕРОМ", 12, 4, 0xFFFFFF, false);
        graphics.drawString(font, switch (section) {
            case "kit" -> "Киты: заполните поля и укажите предметы через запятую";
            case "ore" -> "Цены ресурсов: ID предмета и цена продажи";
            case "role" -> "Экипировка ролей и капитана: броня и предметы через запятую";
            case "events" -> "Таймеры событий (минуты/секунды)";
            default -> "Магазин: ID, название, цена, категория, ID блока";
        }, 12, 158, 0xB8C8D8, false);
        graphics.drawString(font, "Изменение существующего ID обновляет запись; новый ID добавляет запись.", 12, 170, 0x8FA0B0, false);
    }

    @Override public boolean isPauseScreen() { return false; }
}
