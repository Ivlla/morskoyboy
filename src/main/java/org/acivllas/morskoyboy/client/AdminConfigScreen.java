package org.acivllas.morskoyboy.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.menu.AdminConfigMenu;
import org.acivllas.morskoyboy.network.ServerboundAdminConfigPacket;

import java.util.ArrayList;
import java.util.List;

public class AdminConfigScreen extends AbstractContainerScreen<AdminConfigMenu> {
    private String section = "market";
    private String selectedId = "";
    private String selectedName = "";
    private String selectedRole = "pilot";
    private String selectedTeam = "all";
    private String category = "general";
    private int price = 100;
    private int cooldown = 60;
    private int eruptionMinutes = 30, supplyMinutes = 15, smokeSeconds = 90, chestMinutes = 10;
    private final List<Button> entryButtons = new ArrayList<>();
    private int page = 0;
    private int selectedEventIndex = 0;

    public AdminConfigScreen(AdminConfigMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 430;
        imageHeight = 340;
        inventoryLabelY = 250;
    }

    @Override protected void init() {
        super.init();
        int x = leftPos + 8;
        addRenderableWidget(tab("Товары", "market", x, topPos + 6));
        addRenderableWidget(tab("Киты", "kit", x + 82, topPos + 6));
        addRenderableWidget(tab("Ресурсы", "ore", x + 164, topPos + 6));
        addRenderableWidget(tab("Роли", "role", x + 246, topPos + 6));
        addRenderableWidget(tab("События", "events", x + 328, topPos + 6));
        eruptionMinutes = AdminConfigClientData.eruptionMinutes;
        supplyMinutes = AdminConfigClientData.supplyMinutes;
        smokeSeconds = AdminConfigClientData.smokeSeconds;
        chestMinutes = AdminConfigClientData.chestMinutes;
        rebuildEntries();
        addRenderableWidget(Button.builder(Component.literal("− Цена"), b -> { if (section.equals("events")) adjustEvent(-1); else price = Math.max(0, price - 100); rebuildEntries(); })
                .bounds(leftPos + 224, topPos + 154, 88, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+ Цена"), b -> { if (section.equals("events")) adjustEvent(1); else price = Math.min(1_000_000_000, price + 100); rebuildEntries(); })
                .bounds(leftPos + 316, topPos + 154, 88, 20).build());
        addRenderableWidget(Button.builder(Component.literal("− КД"), b -> cooldown = Math.max(0, cooldown - 10))
                .bounds(leftPos + 224, topPos + 178, 88, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+ КД"), b -> cooldown += 10)
                .bounds(leftPos + 316, topPos + 178, 88, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Сохранить"), b -> save())
                .bounds(leftPos + 224, topPos + 202, 88, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Удалить"), b -> delete())
                .bounds(leftPos + 316, topPos + 202, 88, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Добавить / применить"), b -> save())
                .bounds(leftPos + 224, topPos + 226, 180, 22).build());
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> { page = Math.max(0, page - 1); rebuildEntries(); })
                .bounds(leftPos + 224, topPos + 144, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> { page++; rebuildEntries(); })
                .bounds(leftPos + 264, topPos + 144, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Новая запись"), b -> { selectedId = ""; selectedName = ""; clearGrid(); price = 100; })
                .bounds(leftPos + 224, topPos + 250, 180, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Команда: все"), b -> { selectedTeam = "all"; })
                .bounds(leftPos + 224, topPos + 274, 58, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Красная"), b -> { selectedTeam = "red"; })
                .bounds(leftPos + 286, topPos + 274, 58, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Синяя"), b -> { selectedTeam = "blue"; })
                .bounds(leftPos + 348, topPos + 274, 58, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Категория →"), b -> {
            List<String> categories = List.of("general", "air", "defense", "weapons", "ammo");
            category = categories.get((categories.indexOf(category) + 1) % categories.size());
        }).bounds(leftPos + 224, topPos + 312, 84, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(leftPos + 314, topPos + 312, 90, 20).build());
        rebuildEntries();
    }

    private Button tab(String label, String id, int x, int y) {
        return Button.builder(Component.literal(label), b -> {
            section = id; selectedId = ""; page = 0; clearGrid();
            if (id.equals("events")) loadSupplyLoot();
            rebuildEntries();
        })
                .bounds(x, y, 78, 20).build();
    }

    private void rebuildEntries() {
        for (Button button : entryButtons) removeWidget(button);
        entryButtons.clear();
        List<String> values = new ArrayList<>();
        if (section.equals("market")) ModConfigManager.marketProducts.forEach(v -> values.add(v.id + "  $" + v.price));
        if (section.equals("kit")) ModConfigManager.kitDefinitions.forEach(v -> values.add(v.id + "  $" + v.price));
        if (section.equals("ore")) {
            for (int i = 0; i < AdminConfigClientData.oreIds.size(); i++)
                values.add(AdminConfigClientData.oreIds.get(i) + "  $" + AdminConfigClientData.orePrices.get(i));
            values.add("morskoyboy:oil_barrel  $" + AdminConfigClientData.oilPrice);
        }
        if (section.equals("role")) {
            for (int i = 0; i < AdminConfigClientData.roles.size(); i++)
                values.add(AdminConfigClientData.roles.get(i) + " / " + AdminConfigClientData.roleTeams.get(i));
            if (values.isEmpty()) { values.add("pilot"); values.add("sailor"); values.add("paratrooper"); values.add("captain"); }
        }
        if (section.equals("events")) {
            values.add("Извержение: " + eruptionMinutes + " мин");
            values.add("Снабжение: " + supplyMinutes + " мин");
            values.add("Красный дым: " + smokeSeconds + " сек");
            values.add("Время сундука: " + chestMinutes + " мин");
        }
        int maxPage = Math.max(0, (values.size() - 1) / 5);
        page = Math.min(page, maxPage);
        int y = topPos + 34;
        for (int i = page * 5; i < Math.min(values.size(), page * 5 + 5); i++) {
            final int index = i;
            Button button = Button.builder(Component.literal(values.get(i)), b -> selectEntry(index))
                    .bounds(leftPos + 224, y + i * 22, 180, 20).build();
            entryButtons.add(button);
            addRenderableWidget(button);
        }
    }

    private void selectEntry(int index) {
        if (section.equals("market") && index < ModConfigManager.marketProducts.size()) {
            var value = ModConfigManager.marketProducts.get(index);
            selectedId = value.id; selectedName = value.name; price = value.price; category = value.category == null ? "general" : value.category; selectedTeam = value.team == null ? "all" : value.team; clearGrid();
            var blockKey = net.minecraft.resources.ResourceLocation.tryParse(value.blockId);
            if (blockKey != null) { var block = ForgeRegistries.BLOCKS.getValue(blockKey); if (block != null) menu.getConfigInventory().setItem(0, new ItemStack(block)); }
        } else if (section.equals("kit") && index < ModConfigManager.kitDefinitions.size()) {
            var value = ModConfigManager.kitDefinitions.get(index);
            selectedId = value.id; selectedName = value.name; price = value.price; category = value.category == null ? "general" : value.category; cooldown = value.cooldownSeconds; selectedTeam = value.team == null ? "all" : value.team;
            clearGrid();
            for (var item : value.items) putItem(item.item, item.count, 0);
        } else if (section.equals("ore") && index < AdminConfigClientData.oreIds.size()) {
            selectedId = AdminConfigClientData.oreIds.get(index); price = AdminConfigClientData.orePrices.get(index);
            clearGrid(); putItem(selectedId, 1, 0);
        } else if (section.equals("ore") && index == AdminConfigClientData.oreIds.size()) {
            selectedId = "morskoyboy:oil_barrel"; price = AdminConfigClientData.oilPrice;
            clearGrid(); putItem(selectedId, 1, 0);
        } else if (section.equals("role")) {
            selectedRole = index < AdminConfigClientData.roles.size() ? AdminConfigClientData.roles.get(index) : List.of("pilot", "sailor", "paratrooper", "captain").get(index);
            selectedTeam = index < AdminConfigClientData.roleTeams.size() ? AdminConfigClientData.roleTeams.get(index) : "all";
            selectedId = selectedRole; clearGrid();
            if (index < AdminConfigClientData.roleArmor.size()) {
                String armor = AdminConfigClientData.roleArmor.get(index);
                if (!armor.isBlank()) {
                    String[] pieces = armor.split(",");
                    for (int slot = 0; slot < Math.min(4, pieces.length); slot++) putExactItem(pieces[slot], slot);
                }
            }
            if (index < AdminConfigClientData.roleItems.size()) {
                String items = AdminConfigClientData.roleItems.get(index);
                int slot = 4;
                if (!items.isBlank()) for (String token : items.split(",")) {
                    String[] pieces = token.split(":");
                    if (pieces.length >= 3) putItem(pieces[0] + ":" + pieces[1], Integer.parseInt(pieces[2]), slot++);
                }
            }
        } else if (section.equals("events")) {
            selectedEventIndex = index;
        }
    }

    private void loadSupplyLoot() {
        int slot = 0;
        if (AdminConfigClientData.supplyLoot == null || AdminConfigClientData.supplyLoot.isBlank()) return;
        for (String token : AdminConfigClientData.supplyLoot.split(",")) {
            String[] parts = token.split(":");
            if (parts.length >= 3) putItem(parts[0] + ":" + parts[1], Integer.parseInt(parts[2]), slot++);
        }
    }

    private void adjustEvent(int direction) {
        switch (selectedEventIndex) {
            case 0 -> eruptionMinutes = Math.max(1, Math.min(10080, eruptionMinutes + direction));
            case 1 -> supplyMinutes = Math.max(1, Math.min(10080, supplyMinutes + direction));
            case 2 -> smokeSeconds = Math.max(1, Math.min(3600, smokeSeconds + direction * 5));
            case 3 -> chestMinutes = Math.max(1, Math.min(1440, chestMinutes + direction));
        }
    }

    private void clearGrid() { for (int i = 0; i < 27; i++) menu.getConfigInventory().setItem(i, ItemStack.EMPTY); }
    private void putExactItem(String id, int slot) {
        var key = net.minecraft.resources.ResourceLocation.tryParse(id);
        if (key == null) return;
        var item = ForgeRegistries.ITEMS.getValue(key);
        if (item != null && slot >= 0 && slot < 27) menu.getConfigInventory().setItem(slot, new ItemStack(item));
    }
    private void putItem(String id, int count, int start) {
        var key = net.minecraft.resources.ResourceLocation.tryParse(id);
        if (key == null) return;
        var item = ForgeRegistries.ITEMS.getValue(key);
        if (item == null) return;
        int left = count;
        for (int i = start; i < 27 && left > 0; i++) {
            int amount = Math.min(item.getMaxStackSize(), left);
            menu.getConfigInventory().setItem(i, new ItemStack(item, amount));
            left -= amount;
        }
    }

    private String serializeGrid(int start) {
        List<String> parts = new ArrayList<>();
        for (int i = start; i < 27; i++) {
            ItemStack stack = menu.getConfigInventory().getItem(i);
            if (!stack.isEmpty()) {
                var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
                if (id != null) parts.add(id + ":" + stack.getCount());
            }
        }
        return String.join(",", parts);
    }

    private void save() {
        String id = selectedId;
        String name = id;
        String extra = "";
        String entries = serializeGrid(section.equals("role") ? 4 : 0);
        if (section.equals("market")) {
            ItemStack stack = menu.getConfigInventory().getItem(0);
            if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
                tell("Положи продаваемый блок в первый слот сетки."); return;
            }
            extra = ForgeRegistries.BLOCKS.getKey(blockItem.getBlock()).toString();
            if (id.isBlank()) id = ForgeRegistries.BLOCKS.getKey(blockItem.getBlock()).getPath();
            name = selectedName.isBlank() ? stack.getHoverName().getString() : selectedName;
        } else if (section.equals("kit")) {
            if (id.isBlank()) {
                ItemStack first = menu.getConfigInventory().getItem(0);
                if (first.isEmpty()) { tell("Положи предметы в сетку для создания нового кита."); return; }
                id = "custom_" + ForgeRegistries.ITEMS.getKey(first.getItem()).getPath();
                name = "Новый набор";
            } else {
                name = selectedName.isBlank() ? id : selectedName;
            }
        } else if (section.equals("ore")) {
            ItemStack stack = menu.getConfigInventory().getItem(0);
            if (selectedId.equals("morskoyboy:oil_barrel")) id = selectedId;
            else {
                if (stack.isEmpty()) { tell("Положи предмет в первый слот."); return; }
                id = ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
            }
        } else if (section.equals("role")) {
            id = selectedRole;
            extra = serializeArmor();
            name = selectedTeam;
        } else if (section.equals("events")) {
            String loot = serializeGrid(0);
            if (loot.isBlank()) loot = "none";
            MorskoyBoy.CHANNEL.sendToServer(new ServerboundAdminConfigPacket("events", "", "", eruptionMinutes, "", "",
                    loot, supplyMinutes, smokeSeconds, chestMinutes));
            return;
        }
        if (section.equals("market")) entries = selectedTeam;
        if (section.equals("kit")) extra = selectedTeam;
        MorskoyBoy.CHANNEL.sendToServer(new ServerboundAdminConfigPacket(section, id, name, price, category,
                extra, entries, cooldown, 0, 0));
    }

    private String serializeArmor() {
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            ItemStack stack = menu.getConfigInventory().getItem(i);
            if (!stack.isEmpty()) ids.add(ForgeRegistries.ITEMS.getKey(stack.getItem()).toString());
        }
        return String.join(",", ids);
    }

    private void delete() {
        if (selectedId.isBlank()) return;
        MorskoyBoy.CHANNEL.sendToServer(new ServerboundAdminConfigPacket("delete_" + section, selectedId,
                selectedTeam, 0, "", "", "", 0, 0, 0));
    }

    private void tell(String text) {
        if (minecraft.player != null) minecraft.player.displayClientMessage(Component.literal("§c" + text), true);
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xEE151A22);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + 29, 0xFF263746);
        graphics.fill(leftPos + 218, topPos + 32, leftPos + 412, topPos + 300, 0xAA263746);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, "ПУЛЬТ НАСТРОЙКИ", 8, -8, 0xFFFFFF, false);
        graphics.drawString(font, section.equals("role") ? "Первые 4 слота — броня, остальные — вещи" : "Перетащи предметы в сетку слотов", 224, 136, 0xD5E4F0, false);
        graphics.drawString(font, "Цена: $" + price + "   КД: " + cooldown + " сек.", 224, 292, 0xFFFFFF, false);
        graphics.drawString(font, "Команда: " + selectedTeam + "  Категория: " + category, 224, 304, 0xAFC3D5, false);
    }

    @Override public boolean isPauseScreen() { return false; }
}
