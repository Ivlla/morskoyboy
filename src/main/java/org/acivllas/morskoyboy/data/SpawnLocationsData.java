package org.acivllas.morskoyboy.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.HashMap;
import java.util.Map;

public class SpawnLocationsData extends SavedData {
    private final Map<String, BlockPos> preStartSpawns = new HashMap<>();
    private final Map<String, BlockPos> postStartSpawns = new HashMap<>();

    public void setPreStartSpawn(String team, BlockPos pos) {
        if (team == null || team.trim().isEmpty()) return;
        preStartSpawns.put(team.toLowerCase().trim(), pos.immutable());
        this.setDirty();
    }

    public void setPostStartSpawn(String team, BlockPos pos) {
        if (team == null || team.trim().isEmpty()) return;
        postStartSpawns.put(team.toLowerCase().trim(), pos.immutable());
        this.setDirty();
    }

    public void removePreStartSpawn(BlockPos pos) {
        if (preStartSpawns.values().removeIf(p -> p.equals(pos))) {
            this.setDirty();
        }
    }

    public void removePostStartSpawn(BlockPos pos) {
        if (postStartSpawns.values().removeIf(p -> p.equals(pos))) {
            this.setDirty();
        }
    }

    public BlockPos getPreStartSpawn(String team) {
        if (team == null) return null;
        return preStartSpawns.get(team.toLowerCase().trim());
    }

    public BlockPos getPostStartSpawn(String team) {
        if (team == null) return null;
        return postStartSpawns.get(team.toLowerCase().trim());
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag pre = new CompoundTag();
        preStartSpawns.forEach((t, p) -> pre.put(t.toLowerCase().trim(), NbtUtils.writeBlockPos(p)));
        tag.put("preStart", pre);

        CompoundTag post = new CompoundTag();
        postStartSpawns.forEach((t, p) -> post.put(t.toLowerCase().trim(), NbtUtils.writeBlockPos(p)));
        tag.put("postStart", post);
        return tag;
    }

    public static SpawnLocationsData load(CompoundTag tag) {
        SpawnLocationsData data = new SpawnLocationsData();
        if (tag.contains("preStart")) {
            CompoundTag pre = tag.getCompound("preStart");
            for (String key : pre.getAllKeys()) {
                data.preStartSpawns.put(key.toLowerCase().trim(), NbtUtils.readBlockPos(pre.getCompound(key)));
            }
        }
        if (tag.contains("postStart")) {
            CompoundTag post = tag.getCompound("postStart");
            for (String key : post.getAllKeys()) {
                data.postStartSpawns.put(key.toLowerCase().trim(), NbtUtils.readBlockPos(post.getCompound(key)));
            }
        }
        return data;
    }

    public static SpawnLocationsData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(SpawnLocationsData::load, SpawnLocationsData::new, "spawn_locations");
        }
        return new SpawnLocationsData();
    }
}