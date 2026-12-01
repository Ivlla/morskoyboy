package org.acivllas.morskoyboy.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraftforge.network.PacketDistributor;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.map.ClientboundSyncMapConfigPacket;

public class MapConfigData extends SavedData {
    private int centerX = 63;
    private int centerZ = 63;
    private int sizeBlocks = 3967;
    private String mapTexture = "map1";

    public int getCenterX() {
        return centerX;
    }

    public int getCenterZ() {
        return centerZ;
    }

    public int getSizeBlocks() {
        return sizeBlocks;
    }

    public String getMapTexture() {
        return mapTexture;
    }

    public void setCenter(int x, int z) {
        this.centerX = x;
        this.centerZ = z;
        this.setDirty();
    }

    public void setSizeBlocks(int size) {
        this.sizeBlocks = size;
        this.setDirty();
    }

    public void setMapTexture(String texture) {
        this.mapTexture = texture;
        this.setDirty();
    }

    public void syncToAll(ServerLevel level) {
        ClientboundSyncMapConfigPacket packet = new ClientboundSyncMapConfigPacket(centerX, centerZ, sizeBlocks, mapTexture);
        MorskoyBoy.CHANNEL.send(PacketDistributor.ALL.noArg(), packet);
    }

    public void syncToPlayer(ServerPlayer player) {
        ClientboundSyncMapConfigPacket packet = new ClientboundSyncMapConfigPacket(centerX, centerZ, sizeBlocks, mapTexture);
        MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("centerX", centerX);
        tag.putInt("centerZ", centerZ);
        tag.putInt("sizeBlocks", sizeBlocks);
        tag.putString("mapTexture", mapTexture);
        return tag;
    }

    public static MapConfigData load(CompoundTag tag) {
        MapConfigData data = new MapConfigData();
        data.centerX = tag.contains("centerX") ? tag.getInt("centerX") : 63;
        data.centerZ = tag.contains("centerZ") ? tag.getInt("centerZ") : 63;
        data.sizeBlocks = tag.contains("sizeBlocks") ? tag.getInt("sizeBlocks") : 3967;
        data.mapTexture = tag.contains("mapTexture") ? tag.getString("mapTexture") : "map1";
        return data;
    }

    public static MapConfigData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(MapConfigData::load, MapConfigData::new, "map_config_data");
        }
        return new MapConfigData();
    }
}