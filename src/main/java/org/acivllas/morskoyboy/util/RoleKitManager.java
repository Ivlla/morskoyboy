package org.acivllas.morskoyboy.util;

import org.acivllas.morskoyboy.config.ConfigItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.PlayerTeam;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.RoleConfig;

import java.util.List;

public class RoleKitManager {
    public static final String SOULBOUND_TAG = "MorskoyBoyRoleItem";

    public static void updatePlayerInventory(ServerPlayer player, String role) {
        String teamName = "all";
        PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
        if (team != null) {
            teamName = team.getName().toLowerCase();
        }

        final String playerTeam = teamName;

        RoleConfig.RoleKitDefinition def = RoleConfig.roleKits.stream()
                .filter(k -> k.role.equalsIgnoreCase(role))
                .filter(k -> k.team.equalsIgnoreCase(playerTeam))
                .findFirst()
                .orElse(null);

        if (def == null) {
            def = RoleConfig.roleKits.stream()
                    .filter(k -> k.role.equalsIgnoreCase(role))
                    .filter(k -> k.team.equalsIgnoreCase("all"))
                    .findFirst()
                    .orElse(null);
        }

        if (def == null) return;

        clearOldRoleItemsAndRadios(player);

        List<EquipmentSlot> armorSlots = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
        for (int i = 0; i < Math.min(armorSlots.size(), def.armor.size()); i++) {
            String armorId = def.armor.get(i);
            if ("minecraft:air".equals(armorId)) continue;
            Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(armorId));
            if (item != null) {
                ItemStack stack = new ItemStack(item);
                ConfigItems.applyTag(stack, ConfigItems.armorTag(def.armorTags, i));
                markAsRoleItem(stack);
                player.setItemSlot(armorSlots.get(i), stack);
            }
        }

        for (RoleConfig.RoleItem ri : def.items) {
            Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(ri.item));
            if (item != null) {
                ItemStack stack = new ItemStack(item, ri.count);
                ConfigItems.applyTag(stack, ri.nbt);
                markAsRoleItem(stack);
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
            }
        }

        ItemStack radio = new ItemStack(MorskoyBoy.WALKIE_TALKIE.get());
        markAsRoleItem(radio);
        if (!player.getInventory().add(radio)) {
            player.drop(radio, false);
        }

        syncInventory(player);
    }

    public static void updateCaptainInventory(ServerPlayer player) {
        String teamName = "all";
        PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
        if (team != null) {
            teamName = team.getName().toLowerCase();
        }

        final String playerTeam = teamName;

        RoleConfig.CaptainKitDefinition def = RoleConfig.captainKits.stream()
                .filter(k -> k.team.equalsIgnoreCase(playerTeam))
                .findFirst()
                .orElse(null);

        if (def == null) {
            def = RoleConfig.captainKits.stream()
                    .filter(k -> k.team.equalsIgnoreCase("all"))
                    .findFirst()
                    .orElse(null);
        }

        if (def == null) return;

        clearOldRoleItemsAndRadios(player);

        List<EquipmentSlot> armorSlots = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
        for (int i = 0; i < Math.min(armorSlots.size(), def.armor.size()); i++) {
            String armorId = def.armor.get(i);
            if ("minecraft:air".equals(armorId)) continue;
            Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(armorId));
            if (item != null) {
                ItemStack stack = new ItemStack(item);
                ConfigItems.applyTag(stack, ConfigItems.armorTag(def.armorTags, i));
                markAsRoleItem(stack);
                player.setItemSlot(armorSlots.get(i), stack);
            }
        }

        for (RoleConfig.RoleItem ri : def.items) {
            Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(ri.item));
            if (item != null) {
                ItemStack stack = new ItemStack(item, ri.count);
                ConfigItems.applyTag(stack, ri.nbt);
                markAsRoleItem(stack);
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
            }
        }

        ItemStack radio = new ItemStack(MorskoyBoy.WALKIE_TALKIE.get());
        markAsRoleItem(radio);
        if (!player.getInventory().add(radio)) {
            player.drop(radio, false);
        }

        syncInventory(player);
    }

    public static void markAsRoleItem(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(SOULBOUND_TAG, true);
    }

    public static boolean isRoleItem(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(SOULBOUND_TAG);
    }

    public static void clearOldRoleItemsAndRadios(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (isRoleItem(stack) || stack.is(MorskoyBoy.WALKIE_TALKIE.get())) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                ItemStack stack = player.getItemBySlot(slot);
                if (isRoleItem(stack) || stack.is(MorskoyBoy.WALKIE_TALKIE.get())) {
                    player.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
        }
    }

    public static void syncInventory(ServerPlayer player) {
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();

        // Прямая отсылка пакетов синхронизации инвентаря по сетевому каналу игрока
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket(
                player.containerMenu.containerId,
                player.containerMenu.getStateId(),
                player.containerMenu.getItems(),
                player.containerMenu.getCarried()
        ));
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket(
                player.inventoryMenu.containerId,
                player.inventoryMenu.getStateId(),
                player.inventoryMenu.getItems(),
                player.inventoryMenu.getCarried()
        ));
    }
}