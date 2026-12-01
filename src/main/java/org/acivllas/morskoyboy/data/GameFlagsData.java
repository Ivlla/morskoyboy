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
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.ClientboundSyncFlagsPacket;

import java.util.HashSet;
import java.util.Set;

public class GameFlagsData extends SavedData {
    private final Set<BlockPos> redFlags = new HashSet<>();
    private final Set<BlockPos> blueFlags = new HashSet<>();

    public void registerFlag(BlockPos pos, String team) {
        if (team.equalsIgnoreCase("red")) {
            redFlags.add(pos.immutable());
            blueFlags.remove(pos);
        } else if (team.equalsIgnoreCase("blue")) {
            blueFlags.add(pos.immutable());
            redFlags.remove(pos);
        }
        this.setDirty();
    }

    public void removeFlag(BlockPos pos) {
        if (redFlags.remove(pos) || blueFlags.remove(pos)) {
            this.setDirty();
        }
    }

    public int getRedFlagsCount() {
        return redFlags.size();
    }

    public int getBlueFlagsCount() {
        return blueFlags.size();
    }

    public static void syncToAll(ServerLevel level) {
        GameFlagsData data = get(level);
        boolean started = GameStateData.get(level).isGameStarted();
        ClientboundSyncFlagsPacket packet = new ClientboundSyncFlagsPacket(data.getRedFlagsCount(), data.getBlueFlagsCount(), started);
        MorskoyBoy.CHANNEL.send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), packet);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag redList = new ListTag();
        for (BlockPos pos : redFlags) {
            redList.add(NbtUtils.writeBlockPos(pos));
        }
        tag.put("redFlags", redList);

        ListTag blueList = new ListTag();
        for (BlockPos pos : blueFlags) {
            blueList.add(NbtUtils.writeBlockPos(pos));
        }
        tag.put("blueFlags", blueList);

        return tag;
    }

    public static GameFlagsData load(CompoundTag tag) {
        GameFlagsData data = new GameFlagsData();
        if (tag.contains("redFlags")) {
            ListTag redList = tag.getList("redFlags", Tag.TAG_COMPOUND);
            for (int i = 0; i < redList.size(); i++) {
                data.redFlags.add(NbtUtils.readBlockPos(redList.getCompound(i)));
            }
        }
        if (tag.contains("blueFlags")) {
            ListTag blueList = tag.getList("blueFlags", Tag.TAG_COMPOUND);
            for (int i = 0; i < blueList.size(); i++) {
                data.blueFlags.add(NbtUtils.readBlockPos(blueList.getCompound(i)));
            }
        }
        return data;
    }

    public static GameFlagsData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(GameFlagsData::load, GameFlagsData::new, "game_flags");
        }
        return new GameFlagsData();
    }
}