package org.acivllas.morskoyboy.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeamKitsData extends SavedData {
    // team -> kitId -> count
    private final Map<String, Map<String, Integer>> teamKits = new HashMap<>();
    // playerUuid -> kitId -> gameTime expire
    private final Map<UUID, Map<String, Long>> playerCooldowns = new HashMap<>();

    public int getKitCount(String team, String kitId) {
        return teamKits.computeIfAbsent(team.toLowerCase(), k -> new HashMap<>()).getOrDefault(kitId, 0);
    }

    public void addKits(String team, String kitId, int count) {
        Map<String, Integer> kits = teamKits.computeIfAbsent(team.toLowerCase(), k -> new HashMap<>());
        kits.put(kitId, kits.getOrDefault(kitId, 0) + count);
        this.setDirty();
    }

    public boolean takeKit(String team, String kitId, UUID playerUuid, long currentGameTime, int cooldownSeconds) {
        Map<String, Integer> kits = teamKits.computeIfAbsent(team.toLowerCase(), k -> new HashMap<>());
        int currentCount = kits.getOrDefault(kitId, 0);
        if (currentCount <= 0) return false;

        // Проверка КД
        Map<String, Long> cds = playerCooldowns.computeIfAbsent(playerUuid, p -> new HashMap<>());
        long expireTime = cds.getOrDefault(kitId, 0L);
        if (currentGameTime < expireTime) {
            return false;
        }

        // Выдача
        kits.put(kitId, currentCount - 1);
        cds.put(kitId, currentGameTime + (cooldownSeconds * 20L));
        this.setDirty();
        return true;
    }

    public long getCooldownRemaining(UUID playerUuid, String kitId, long currentGameTime) {
        Map<String, Long> cds = playerCooldowns.get(playerUuid);
        if (cds == null) return 0;
        long expireTime = cds.getOrDefault(kitId, 0L);
        return Math.max(0, expireTime - currentGameTime);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag kitsTag = new CompoundTag();
        teamKits.forEach((team, map) -> {
            CompoundTag teamTag = new CompoundTag();
            map.forEach(teamTag::putInt);
            kitsTag.put(team, teamTag);
        });
        tag.put("teamKits", kitsTag);

        CompoundTag cdTag = new CompoundTag();
        playerCooldowns.forEach((uuid, map) -> {
            CompoundTag playerTag = new CompoundTag();
            map.forEach(playerTag::putLong);
            cdTag.put(uuid.toString(), playerTag);
        });
        tag.put("playerCooldowns", cdTag);

        return tag;
    }

    public static TeamKitsData load(CompoundTag tag) {
        TeamKitsData data = new TeamKitsData();
        if (tag.contains("teamKits")) {
            CompoundTag kitsTag = tag.getCompound("teamKits");
            for (String team : kitsTag.getAllKeys()) {
                CompoundTag teamTag = kitsTag.getCompound(team);
                Map<String, Integer> map = data.teamKits.computeIfAbsent(team, k -> new HashMap<>());
                for (String kitId : teamTag.getAllKeys()) {
                    map.put(kitId, teamTag.getInt(kitId));
                }
            }
        }
        if (tag.contains("playerCooldowns")) {
            CompoundTag cdTag = tag.getCompound("playerCooldowns");
            for (String uuidStr : cdTag.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    CompoundTag playerTag = cdTag.getCompound(uuidStr);
                    Map<String, Long> map = data.playerCooldowns.computeIfAbsent(uuid, p -> new HashMap<>());
                    for (String kitId : playerTag.getAllKeys()) {
                        map.put(kitId, playerTag.getLong(kitId));
                    }
                } catch (IllegalArgumentException e) {
                    e.printStackTrace();
                }
            }
        }
        return data;
    }

    public static TeamKitsData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(TeamKitsData::load, TeamKitsData::new, "teamkitsdata");
        }
        return new TeamKitsData();
    }
}