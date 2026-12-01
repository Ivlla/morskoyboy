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

import java.util.HashMap;
import java.util.Map;

public class DeliveryPadsData extends SavedData {
    private final Map<BlockPos, String> pads = new HashMap<>();

    public void registerPad(BlockPos pos, String team) {
        pads.put(pos.immutable(), team.toLowerCase());
        this.setDirty();
    }

    public void removePad(BlockPos pos) {
        if (pads.remove(pos) != null) {
            this.setDirty();
        }
    }

    public BlockPos findPadForTeam(String team) {
        String targetTeam = team.toLowerCase();
        for (Map.Entry<BlockPos, String> entry : pads.entrySet()) {
            if (entry.getValue().equals(targetTeam)) {
                return entry.getKey();
            }
        }
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        pads.forEach((pos, team) -> {
            CompoundTag padTag = new CompoundTag();
            padTag.put("pos", NbtUtils.writeBlockPos(pos));
            padTag.putString("team", team);
            list.add(padTag);
        });
        tag.put("pads", list);
        return tag;
    }

    public static DeliveryPadsData load(CompoundTag tag) {
        DeliveryPadsData data = new DeliveryPadsData();
        if (tag.contains("pads")) {
            ListTag list = tag.getList("pads", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag padTag = list.getCompound(i);
                BlockPos pos = NbtUtils.readBlockPos(padTag.getCompound("pos"));
                String team = padTag.getString("team");
                data.pads.put(pos, team);
            }
        }
        return data;
    }

    public static DeliveryPadsData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(DeliveryPadsData::load, DeliveryPadsData::new, "delivery_pads");
        }
        return new DeliveryPadsData();
    }
}