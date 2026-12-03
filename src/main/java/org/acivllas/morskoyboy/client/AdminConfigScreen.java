package org.acivllas.morskoyboy.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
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
    private String pendingId = "", pendingTeam = "";
    private String selectedName = "";
    private String selectedTeam = "all";
    private String category = "general";
    private int price = 100, cooldown = 60;
    private static final int PAGE_SIZE = 3;
    private final List<Button> entryButtons = new ArrayList<>();
    private final EditBox[] eventFields = new EditBox[4];
    private final String[] eventLabels = {"Предохранитель, мин", "Снабжение, мин", "Дым, сек", "Сундук, мин"};
    private EditBox idBox, nameBox, priceBox, cooldownBox;
    private Button previous, next, newButton, deleteButton, teamButton, categoryButton;
    private int page, revision;

    public AdminConfigScreen(AdminConfigMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 320;
        imageHeight = 224;
    }

    private boolean is(String value) { return section.equals(value); }
    private boolean product() { return is("kit") || is("market"); }

    private Button button(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(leftPos + x, topPos + y, w, 16).build());
    }

    private EditBox field(String label, int y, boolean numeric) {
        EditBox box = new EditBox(font, leftPos + 235, topPos + y, 78, 14, Component.literal(label));
        box.setMaxLength(numeric ? 10 : 128);
        if (numeric) box.setFilter(v -> v.matches("[0-9]*"));
        return addRenderableWidget(box);
    }

    @Override protected void init() {
        super.init();
        entryButtons.clear();
        String[] ids = {"market", "kit", "ore", "role", "events"};
        String[] labels = {"Товары", "Киты", "Ресурсы", "Роли", "События"};
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            button(labels[i], 4 + i * 63, 4, 61, () -> {
                section = id;
                page = 0;
                resetForm();
                rebuildEntries();
            });
        }
        previous = button("‹", 176, 77, 25, () -> { page--; rebuildEntries(); });
        next = button("›", 289, 77, 25, () -> { page++; rebuildEntries(); });
        idBox = field("ID", 98, false);
        nameBox = field("Название", 116, false);
        priceBox = field("Цена", 134, true);
        cooldownBox = field("КД, сек", 152, true);
        for (int i = 0; i < 4; i++) eventFields[i] = field(eventLabels[i], 40 + i * 23, true);
        teamButton = button("", 175, 172, 65, () -> {
            selectedTeam = switch (selectedTeam) { case "all" -> "red"; case "red" -> "blue"; default -> "all"; };
            updateButtons();
        });
        categoryButton = button("", 242, 172, 72, () -> {
            List<String> options = List.of("general", "air", "defense", "weapons", "ammo");
            category = options.get((options.indexOf(category) + 1) % options.size());
            updateButtons();
        });
        button("Сохранить", 175, 200, 74, this::save);
        deleteButton = button("Удалить", 251, 200, 63, this::delete);
        newButton = button("Новая запись", 8, 200, 98, this::resetForm);
        button("Выход", 109, 200, 57, this::onClose);
        revision = AdminConfigClientData.revision;
        showForm();
        rebuildEntries();
    }

    private void resetForm() {
        pendingId = selectedId = selectedName = "";
        category = "general";
        selectedTeam = "all";
        price = 100;
        cooldown = 60;
        clearGrid();
        if (is("events")) loadSupplyLoot();
        showForm();
    }

    private void showForm() {
        idBox.visible = product() || is("role");
        idBox.setEditable(selectedId.isEmpty());
        idBox.setValue(selectedId);
        nameBox.visible = product();
        nameBox.setValue(selectedName);
        priceBox.visible = product() || is("ore");
        priceBox.setValue(Integer.toString(price));
        cooldownBox.visible = is("kit");
        cooldownBox.setValue(Integer.toString(cooldown));
        int[] times = {AdminConfigClientData.eruptionMinutes, AdminConfigClientData.supplyMinutes,
                AdminConfigClientData.smokeSeconds, AdminConfigClientData.chestMinutes};
        for (int i = 0; i < times.length; i++) {
            eventFields[i].visible = is("events");
            eventFields[i].setValue(Integer.toString(times[i]));
        }
        updateButtons();
    }

    private void updateButtons() {
        teamButton.visible = product() || is("role");
        teamButton.active = !is("role") || selectedId.isEmpty();
        teamButton.setMessage(Component.literal(selectedTeam));
        categoryButton.visible = product();
        categoryButton.setMessage(Component.literal(category));
        newButton.visible = deleteButton.visible = !is("events");
        deleteButton.active = !selectedId.isEmpty() && !(is("ore") && selectedId.equals("morskoyboy:oil_barrel"));
    }

    @Override protected void containerTick() {
        super.containerTick();
        if (revision != AdminConfigClientData.revision) {
            revision = AdminConfigClientData.revision;
            if (!pendingId.isEmpty()) {
                int index = findEntry(pendingId, pendingTeam);
                if (index >= 0) {
                    page = index / PAGE_SIZE;
                    selectEntry(index);
                }
            } else if (!selectedId.isEmpty() && findEntry(selectedId, selectedTeam) < 0) {
                resetForm();
            }
            rebuildEntries();
        }
    }

    private int findEntry(String id, String team) {
        if (is("market")) {
            for (int i = 0; i < ModConfigManager.marketProducts.size(); i++)
                if (id.equals(ModConfigManager.marketProducts.get(i).id)) return i;
        } else if (is("kit")) {
            for (int i = 0; i < ModConfigManager.kitDefinitions.size(); i++)
                if (id.equals(ModConfigManager.kitDefinitions.get(i).id)) return i;
        } else if (is("ore")) {
            return id.equals("morskoyboy:oil_barrel") ? AdminConfigClientData.oreIds.size() : AdminConfigClientData.oreIds.indexOf(id);
        } else if (is("role")) {
            for (int i = 0; i < AdminConfigClientData.roles.size(); i++)
                if (id.equalsIgnoreCase(AdminConfigClientData.roles.get(i)) && team.equalsIgnoreCase(AdminConfigClientData.roleTeams.get(i))) return i;
        }
        return -1;
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (key != 256 && getFocused() instanceof EditBox box && box.visible && box.canConsumeInput()) {
            box.keyPressed(key, scan, modifiers);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override protected void slotClicked(Slot slot, int index, int mouseButton, ClickType type) {
        if (slot != null && slot.container == menu.getConfigInventory()) {
            if (type == ClickType.PICKUP) {
                ItemStack copy = menu.getCarried().copy();
                if (mouseButton == 1 && !copy.isEmpty()) copy.setCount(1);
                slot.set(copy);
            }
            return;
        }
        if (slot != null && type == ClickType.QUICK_MOVE && slot.hasItem()) {
            for (int i = 0; i < 27; i++) {
                if (menu.getConfigInventory().getItem(i).isEmpty()) {
                    menu.getConfigInventory().setItem(i, slot.getItem().copy());
                    break;
                }
            }
            return;
        }
        super.slotClicked(slot, index, mouseButton, type);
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
        }
        int maxPage = Math.max(0, (values.size() - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, maxPage));
        previous.visible = next.visible = !is("events");
        previous.active = page > 0;
        next.active = page < maxPage;
        for (int i = page * PAGE_SIZE; i < Math.min(values.size(), page * PAGE_SIZE + PAGE_SIZE); i++) {
            final int index = i;
            Button button = Button.builder(Component.literal(font.plainSubstrByWidth(values.get(i), 132)), b -> selectEntry(index))
                    .bounds(leftPos + 175, topPos + 23 + (i % PAGE_SIZE) * 18, 139, 16).build();
            entryButtons.add(button);
            addRenderableWidget(button);
        }
    }

    private void selectEntry(int index) {
        pendingId = "";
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
            selectedId = AdminConfigClientData.roles.get(index);
            selectedTeam = AdminConfigClientData.roleTeams.get(index); clearGrid();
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
        }
        showForm();
    }

    private void loadSupplyLoot() {
        int slot = 0;
        if (AdminConfigClientData.supplyLoot == null || AdminConfigClientData.supplyLoot.isBlank()) return;
        for (String token : AdminConfigClientData.supplyLoot.split(",")) {
            String[] parts = token.split(":");
            if (parts.length >= 3) putItem(parts[0] + ":" + parts[1], Integer.parseInt(parts[2]), slot++);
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
            if (!menu.getConfigInventory().getItem(i).isEmpty()) continue;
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
        String id = idBox.visible ? idBox.getValue().trim() : selectedId;
        selectedName = nameBox.getValue().trim();
        try {
            if (priceBox.visible) price = number(priceBox, 0, 1_000_000_000, "Цена");
            if (cooldownBox.visible) cooldown = number(cooldownBox, 0, 31_536_000, "КД");
            if (is("events")) {
                String loot = serializeGrid(0);
                MorskoyBoy.CHANNEL.sendToServer(new ServerboundAdminConfigPacket("events", "", "",
                        number(eventFields[0], 1, 10080, eventLabels[0]), "", "", loot.isEmpty() ? "none" : loot,
                        number(eventFields[1], 1, 10080, eventLabels[1]), number(eventFields[2], 1, 3600, eventLabels[2]),
                        number(eventFields[3], 1, 1440, eventLabels[3])));
                return;
            }
        } catch (IllegalArgumentException ex) { tell(ex.getMessage()); return; }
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
            if (entries.isEmpty()) { tell("Добавь предметы в набор."); return; }
            if (id.isBlank()) { tell("Введи ID набора."); return; }
            name = selectedName.isBlank() ? id : selectedName;
        } else if (section.equals("ore")) {
            ItemStack stack = menu.getConfigInventory().getItem(0);
            if (!selectedId.isEmpty()) id = selectedId;
            else {
                if (stack.isEmpty()) { tell("Положи предмет в первый слот."); return; }
                id = ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
            }
        } else if (section.equals("role")) {
            if (id.isBlank()) { tell("Введи ID роли."); return; }
            extra = serializeArmor();
            name = selectedTeam;
        }
        if (selectedId.isEmpty()) {
            if (findEntry(id, selectedTeam) >= 0) { tell("Запись с таким ID уже существует."); return; }
            pendingId = id;
            pendingTeam = selectedTeam;
        }
        if (section.equals("market")) entries = selectedTeam;
        if (section.equals("kit")) extra = selectedTeam;
        MorskoyBoy.CHANNEL.sendToServer(new ServerboundAdminConfigPacket(selectedId.isEmpty() ? "create_" + section : section, id, name, price, category,
                extra, entries, cooldown, 0, 0));
    }

    private int number(EditBox box, int min, int max, String label) {
        try {
            int value = Integer.parseInt(box.getValue());
            if (value >= min && value <= max) return value;
        } catch (NumberFormatException ignored) {}
        throw new IllegalArgumentException(label + ": введи целое число от " + min + " до " + max);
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
        resetForm();
    }

    private void tell(String text) {
        if (minecraft.player != null) minecraft.player.displayClientMessage(Component.literal("§c" + text), true);
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xEE151A22);
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x, y = topPos + slot.y;
            graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8496A5);
            graphics.fill(x, y, x + 16, y + 16, 0xFF34414E);
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int c = 0xFFFFFF;
        g.drawString(font, is("role") ? "Броня 1–4, далее вещи" : is("events") ? "Лут снабжения" : "Предметы записи", 8, 25, c, false);
        g.drawString(font, "Инвентарь", 8, 91, c, false);
        g.drawString(font, "Shift + клик — копия в сетку", 8, 186, 0xBBCEDD, false);
        if (is("events")) {
            for (int i = 0; i < 4; i++) g.drawString(font, eventLabels[i], 176, 28 + i * 23, c, false);
        } else {
            g.drawString(font, "Стр. " + (page + 1), 221, 81, c, false);
            if (idBox.visible) g.drawString(font, "ID", 176, 101, c, false);
            if (nameBox.visible) g.drawString(font, "Название", 176, 119, c, false);
            if (priceBox.visible) g.drawString(font, "Цена", 176, 137, c, false);
            if (cooldownBox.visible) g.drawString(font, "КД, сек", 176, 155, c, false);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
