package org.acivllas.morskoyboy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class RoleConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_DIR = new File(FMLPaths.CONFIGDIR.get().toFile(), "MorskoyBoy");
    private static final File ROLE_FILE = new File(CONFIG_DIR, "RoleConfig.json");

    public static List<RoleKitDefinition> roleKits = new ArrayList<>();
    public static List<CaptainKitDefinition> captainKits = new ArrayList<>();

    public static class RoleItem extends ModConfigManager.KitItem {
        public RoleItem() { super("", 1); }
        public RoleItem(String item, int count) { super(item, count); }
        public RoleItem(ModConfigManager.KitItem entry) { super(entry.item, entry.count, entry.nbt); }
    }

    public static class RoleKitDefinition {
        public String role;
        public String team;
        public List<String> armorTags = new ArrayList<>();
        public List<String> armor = new ArrayList<>();
        public List<RoleItem> items = new ArrayList<>();

        public RoleKitDefinition() {} // Для корректного парсинга GSON

        public RoleKitDefinition(String role, String team, List<String> armor, List<RoleItem> items) {
            this.role = role;
            this.team = team != null ? team : "all";
            this.armor = armor;
            this.items = items;
        }
    }

    public static class CaptainKitDefinition {
        public String team;
        public List<String> armorTags = new ArrayList<>();
        public List<String> armor = new ArrayList<>();
        public List<RoleItem> items = new ArrayList<>();

        public CaptainKitDefinition() {} // Для корректного парсинга GSON

        public CaptainKitDefinition(String team, List<String> armor, List<RoleItem> items) {
            this.team = team != null ? team : "all";
            this.armor = armor;
            this.items = items;
        }
    }

    private static class RoleConfigData {
        public List<RoleKitDefinition> roles = new ArrayList<>();
        public List<CaptainKitDefinition> captains = new ArrayList<>();
    }

    public static void load() {
        if (!CONFIG_DIR.exists()) CONFIG_DIR.mkdirs();
        if (!ROLE_FILE.exists()) {
            populateDefaults();
            save();
        } else {
            try (Reader reader = new InputStreamReader(new FileInputStream(ROLE_FILE), StandardCharsets.UTF_8)) {
                RoleConfigData data = GSON.fromJson(reader, RoleConfigData.class);
                if (data != null) {
                    if (data.roles != null && !data.roles.isEmpty()) {
                        data.roles.removeIf(Objects::isNull);
                        roleKits = data.roles;
                    } else {
                        populateDefaultRoles();
                    }
                    if (data.captains != null && !data.captains.isEmpty()) {
                        data.captains.removeIf(Objects::isNull);
                        captainKits = data.captains;
                    } else {
                        populateDefaultCaptains();
                    }
                } else {
                    populateDefaults();
                }
            } catch (Exception e) {
                e.printStackTrace();
                populateDefaults();
            }
        }
    }

    private static void populateDefaults() {
        populateDefaultRoles();
        populateDefaultCaptains();
    }

    private static void populateDefaultRoles() {
        roleKits.clear();
        roleKits.add(new RoleKitDefinition(
                "pilot", "all",
                List.of("minecraft:iron_helmet", "minecraft:iron_chestplate", "minecraft:iron_leggings", "minecraft:iron_boots"),
                List.of(new RoleItem("minecraft:iron_sword", 1), new RoleItem("minecraft:cooked_beef", 16))
        ));

        roleKits.add(new RoleKitDefinition(
                "sailor", "all",
                List.of("minecraft:chainmail_helmet", "minecraft:chainmail_chestplate", "minecraft:chainmail_leggings", "minecraft:chainmail_boots"),
                List.of(new RoleItem("minecraft:iron_axe", 1), new RoleItem("minecraft:cooked_beef", 16))
        ));

        roleKits.add(new RoleKitDefinition(
                "paratrooper", "blue",
                List.of("minecraft:leather_helmet", "minecraft:leather_chestplate", "minecraft:leather_leggings", "minecraft:leather_boots"),
                List.of(new RoleItem("minecraft:bow", 1), new RoleItem("minecraft:arrow", 64), new RoleItem("minecraft:cooked_beef", 16))
        ));

        roleKits.add(new RoleKitDefinition(
                "paratrooper", "red",
                List.of("minecraft:golden_helmet", "minecraft:golden_chestplate", "minecraft:golden_leggings", "minecraft:golden_boots"),
                List.of(new RoleItem("minecraft:bow", 1), new RoleItem("minecraft:arrow", 64), new RoleItem("minecraft:cooked_beef", 16))
        ));
    }

    private static void populateDefaultCaptains() {
        captainKits.clear();
        captainKits.add(new CaptainKitDefinition(
                "all",
                List.of("minecraft:diamond_helmet", "minecraft:diamond_chestplate", "minecraft:diamond_leggings", "minecraft:diamond_boots"),
                List.of(new RoleItem("minecraft:diamond_sword", 1), new RoleItem("minecraft:cooked_beef", 32))
        ));

        captainKits.add(new CaptainKitDefinition(
                "blue",
                List.of("minecraft:diamond_helmet", "minecraft:diamond_chestplate", "minecraft:diamond_leggings", "minecraft:diamond_boots"),
                List.of(new RoleItem("minecraft:diamond_sword", 1), new RoleItem("minecraft:cooked_beef", 32))
        ));

        captainKits.add(new CaptainKitDefinition(
                "red",
                List.of("minecraft:netherite_helmet", "minecraft:netherite_chestplate", "minecraft:netherite_leggings", "minecraft:netherite_boots"),
                List.of(new RoleItem("minecraft:netherite_sword", 1), new RoleItem("minecraft:cooked_beef", 32))
        ));
    }

    public static void save() {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(ROLE_FILE), StandardCharsets.UTF_8)) {
            RoleConfigData data = new RoleConfigData();
            data.roles = roleKits;
            data.captains = captainKits;
            GSON.toJson(data, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}