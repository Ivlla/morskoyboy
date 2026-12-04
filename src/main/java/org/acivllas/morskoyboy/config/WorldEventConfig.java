package org.acivllas.morskoyboy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class WorldEventConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = FMLPaths.CONFIGDIR.get().resolve("MorskoyBoy/WorldEvents.json").toFile();

    public static Settings settings = new Settings();

    public static final class Settings {
        public int oilBarrelPrice = 1000;
        public int eruptionIntervalMinutes = 30;
        public int supplyDropIntervalMinutes = 15;
        public int supplySmokeSeconds = 90;
        public int supplyChestLifetimeMinutes = 10;
        public List<LootEntry> supplyLoot = new ArrayList<>(List.of(
                new LootEntry("minecraft:iron_ingot", 32),
                new LootEntry("minecraft:golden_apple", 2),
                new LootEntry("minecraft:gold_ingot", 16),
                new LootEntry("minecraft:arrow", 64)
        ));
    }

    public static final class LootEntry extends ModConfigManager.KitItem {
        public LootEntry() { super("", 1); }
        public LootEntry(String item, int count) { super(item, count); }
        public LootEntry(ModConfigManager.KitItem entry) { super(entry.item, entry.count, entry.nbt); }
    }

    private WorldEventConfig() {}

    public static void load() {
        File parent = FILE.getParentFile();
        if (!parent.exists()) parent.mkdirs();
        if (!FILE.exists()) {
            save();
            return;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(FILE), StandardCharsets.UTF_8)) {
            Settings loaded = GSON.fromJson(reader, Settings.class);
            if (loaded != null) settings = loaded;
        } catch (Exception exception) {
            exception.printStackTrace();
            settings = new Settings();
        }
        settings.oilBarrelPrice = Math.max(0, Math.min(1_000_000_000, settings.oilBarrelPrice));
        settings.eruptionIntervalMinutes = Math.max(1, settings.eruptionIntervalMinutes);
        settings.supplyDropIntervalMinutes = Math.max(1, settings.supplyDropIntervalMinutes);
        settings.supplySmokeSeconds = Math.max(1, settings.supplySmokeSeconds);
        settings.supplyChestLifetimeMinutes = Math.max(1, settings.supplyChestLifetimeMinutes);
        if (settings.supplyLoot == null) settings.supplyLoot = new ArrayList<>();
    }

    public static void saveFromGame() { save(); }

    private static void save() {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(FILE), StandardCharsets.UTF_8)) {
            GSON.toJson(settings, writer);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }
}