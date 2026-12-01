package org.acivllas.morskoyboy.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class GameStateData extends SavedData {
    // 2 часа = 120 минут * 60 секунд * 20 тиков = 144000 тиков
    public static final int HARDCORE_DELAY_TICKS = 144000;

    private boolean gameStarted = false;
    private int gameTicks = 0;
    private boolean hardcoreActive = false;

    public boolean isGameStarted() {
        return gameStarted;
    }

    public void setGameStarted(boolean started) {
        this.gameStarted = started;
        this.gameTicks = 0;
        this.hardcoreActive = false;
        this.setDirty();
    }

    public int getGameTicks() {
        return gameTicks;
    }

    public void setGameTicks(int ticks) {
        this.gameTicks = ticks;
        this.setDirty();
    }

    public boolean isHardcoreActive() {
        return hardcoreActive;
    }

    public void setHardcoreActive(boolean hardcoreActive) {
        this.hardcoreActive = hardcoreActive;
        this.setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("gameStarted", gameStarted);
        tag.putInt("gameTicks", gameTicks);
        tag.putBoolean("hardcoreActive", hardcoreActive);
        return tag;
    }

    public static GameStateData load(CompoundTag tag) {
        GameStateData data = new GameStateData();
        data.gameStarted = tag.getBoolean("gameStarted");
        data.gameTicks = tag.getInt("gameTicks");
        data.hardcoreActive = tag.getBoolean("hardcoreActive");
        return data;
    }

    public static GameStateData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(GameStateData::load, GameStateData::new, "game_state");
        }
        return new GameStateData();
    }
}