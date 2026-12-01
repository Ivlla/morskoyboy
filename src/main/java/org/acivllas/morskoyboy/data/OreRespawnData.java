package org.acivllas.morskoyboy.data;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.ArrayList;
import java.util.List;

public class OreRespawnData extends SavedData {
    private final List<RespawnEntry> scheduledRespawns = new ArrayList<>();

    public static class RespawnEntry {
        public final BlockPos pos;
        public final BlockState state;
        public final long respawnTime;

        public RespawnEntry(BlockPos pos, BlockState state, long respawnTime) {
            this.pos = pos;
            this.state = state;
            this.respawnTime = respawnTime;
        }
    }

    public void scheduleRespawn(BlockPos pos, BlockState state, long respawnTime) {
        scheduledRespawns.add(new RespawnEntry(pos.immutable(), state, respawnTime));
        this.setDirty();
    }

    public List<RespawnEntry> getScheduledRespawns() {
        return scheduledRespawns;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (RespawnEntry entry : scheduledRespawns) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.put("pos", NbtUtils.writeBlockPos(entry.pos));
            entryTag.put("state", NbtUtils.writeBlockState(entry.state));
            entryTag.putLong("time", entry.respawnTime);
            list.add(entryTag);
        }
        tag.put("respawns", list);
        return tag;
    }

    public static OreRespawnData load(CompoundTag tag) {
        OreRespawnData data = new OreRespawnData();
        if (tag.contains("respawns")) {
            ListTag list = tag.getList("respawns", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag entryTag = list.getCompound(i);
                BlockPos pos = NbtUtils.readBlockPos(entryTag.getCompound("pos"));
                BlockState state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), entryTag.getCompound("state"));
                long time = entryTag.getLong("time");
                data.scheduledRespawns.add(new RespawnEntry(pos, state, time));
            }
        }
        return data;
    }

    public static OreRespawnData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(OreRespawnData::load, OreRespawnData::new, "ore_respawns");
        }
        return new OreRespawnData();
    }
}