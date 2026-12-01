package org.acivllas.morskoyboy.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.HashSet;
import java.util.Set;

public class EruptionBlocksData extends SavedData {
    private final Set<BlockPos> blocks = new HashSet<>();

    public void registerBlock(BlockPos pos) {
        blocks.add(pos.immutable());
        this.setDirty();
    }

    public void removeBlock(BlockPos pos) {
        if (blocks.remove(pos)) {
            this.setDirty();
        }
    }

    public Set<BlockPos> getBlocks() {
        return blocks;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (BlockPos pos : blocks) {
            list.add(NbtUtils.writeBlockPos(pos));
        }
        tag.put("blocks", list);
        return tag;
    }

    public static EruptionBlocksData load(CompoundTag tag) {
        EruptionBlocksData data = new EruptionBlocksData();
        if (tag.contains("blocks")) {
            ListTag list = tag.getList("blocks", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                data.blocks.add(NbtUtils.readBlockPos(list.getCompound(i)));
            }
        }
        return data;
    }

    public static EruptionBlocksData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(EruptionBlocksData::load, EruptionBlocksData::new, "eruption_blocks");
        }
        return new EruptionBlocksData();
    }
}