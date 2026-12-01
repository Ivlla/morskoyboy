package org.acivllas.morskoyboy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.*;
import java.nio.charset.StandardCharsets;

public final class WorldEventConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = FMLPaths.CONFIGDIR.get().resolve("MorskoyBoy/WorldEvents.json").toFile();

    public static Settings settings = new Settings();

    public static final class Settings {
        public int eruptionIntervalMinutes = 30;
        public int supplyDropIntervalMinutes = 15;
        public int supplySmokeSeconds = 90;
        public int supplyChestLifetimeMinutes = 10;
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
        settings.eruptionIntervalMinutes = Math.max(1, settings.eruptionIntervalMinutes);
        settings.supplyDropIntervalMinutes = Math.max(1, settings.supplyDropIntervalMinutes);
        settings.supplySmokeSeconds = Math.max(1, settings.supplySmokeSeconds);
        settings.supplyChestLifetimeMinutes = Math.max(1, settings.supplyChestLifetimeMinutes);
    }

    private static void save() {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(FILE), StandardCharsets.UTF_8)) {
            GSON.toJson(settings, writer);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }
}