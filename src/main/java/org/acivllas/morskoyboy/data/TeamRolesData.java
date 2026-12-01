package org.acivllas.morskoyboy.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.scores.PlayerTeam;

import java.util.*;

public class TeamRolesData extends SavedData {
    private final Map<String, String> captains = new HashMap<>(); // team -> UUID string
    private final Map<String, String> roles = new HashMap<>(); // playerUuid -> role string
    private final Map<String, Set<String>> commanders = new HashMap<>(); // team_role -> Set of UUIDs
    private final Map<String, String> playerTeams = new HashMap<>(); // playerUuid -> teamName

    public TeamRolesData() {
        captains.put("blue", "");
        captains.put("red", "");
    }

    public String getCaptain(String team) {
        return captains.getOrDefault(team.toLowerCase(), "");
    }

    public void setCaptain(String team, String playerUuid) {
        captains.put(team.toLowerCase(), playerUuid);
        playerTeams.put(playerUuid, team.toLowerCase());
        this.setDirty();
    }

    public String getPlayerRole(String playerUuid) {
        return roles.getOrDefault(playerUuid, "paratrooper");
    }

    public int getRoleCount(String team, String role) {
        int count = 0;
        String targetRole = role.toLowerCase();
        for (Map.Entry<String, String> entry : roles.entrySet()) {
            if (entry.getValue().equals(targetRole)) {
                if (isPlayerOnTeam(entry.getKey(), team)) {
                    count++;
                }
            }
        }
        return count;
    }

    private boolean isPlayerOnTeam(String playerUuid, String team) {
        String storedTeam = playerTeams.get(playerUuid);
        if (storedTeam != null) {
            return storedTeam.equalsIgnoreCase(team);
        }

        net.minecraft.server.MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            try {
                UUID uuid = UUID.fromString(playerUuid);
                ServerPlayer player = server.getPlayerList().getPlayer(uuid);
                if (player != null) {
                    PlayerTeam playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                    if (playerTeam != null) {
                        String tName = playerTeam.getName().toLowerCase();
                        playerTeams.put(playerUuid, tName);
                        return tName.equalsIgnoreCase(team);
                    }
                }
            } catch (Exception e) {
                // Игнорируем ошибки парсинга UUID
            }
        }
        return false;
    }

    public boolean setPlayerRole(String team, String playerUuid, String role) {
        String targetRole = role.toLowerCase();
        if (!targetRole.equals("pilot") && !targetRole.equals("sailor") && !targetRole.equals("paratrooper")) {
            return false;
        }

        if (targetRole.equals("pilot") || targetRole.equals("sailor")) {
            int count = getRoleCount(team, targetRole);
            if (count >= 5) {
                return false;
            }
        }

        String oldRole = getPlayerRole(playerUuid);
        if (!oldRole.equals(targetRole)) {
            removeCommander(team, oldRole, playerUuid);
        }

        playerTeams.put(playerUuid, team.toLowerCase());
        roles.put(playerUuid, targetRole);
        this.setDirty();
        return true;
    }

    public boolean isCommander(String team, String role, String playerUuid) {
        String key = team.toLowerCase() + "_" + role.toLowerCase();
        return commanders.computeIfAbsent(key, k -> new HashSet<>()).contains(playerUuid);
    }

    public void toggleCommander(String team, String role, String playerUuid) {
        String key = team.toLowerCase() + "_" + role.toLowerCase();
        Set<String> set = commanders.computeIfAbsent(key, k -> new HashSet<>());
        if (set.contains(playerUuid)) {
            set.remove(playerUuid);
        } else {
            set.clear();
            set.add(playerUuid);
        }
        this.setDirty();
    }

    public void removeCommander(String team, String role, String playerUuid) {
        String key = team.toLowerCase() + "_" + role.toLowerCase();
        if (commanders.containsKey(key)) {
            commanders.get(key).remove(playerUuid);
            this.setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag caps = new CompoundTag();
        captains.forEach(caps::putString);
        tag.put("captains", caps);

        CompoundTag rolesTag = new CompoundTag();
        roles.forEach(rolesTag::putString);
        tag.put("roles", rolesTag);

        CompoundTag cmds = new CompoundTag();
        commanders.forEach((key, set) -> {
            net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
            for (String uuid : set) {
                list.add(net.minecraft.nbt.StringTag.valueOf(uuid));
            }
            cmds.put(key, list);
        });
        tag.put("commanders", cmds);

        CompoundTag pTeams = new CompoundTag();
        playerTeams.forEach(pTeams::putString);
        tag.put("playerTeams", pTeams);

        return tag;
    }

    public static TeamRolesData load(CompoundTag tag) {
        TeamRolesData data = new TeamRolesData();
        if (tag.contains("captains")) {
            CompoundTag caps = tag.getCompound("captains");
            for (String team : data.captains.keySet()) {
                if (caps.contains(team)) {
                    data.captains.put(team, caps.getString(team));
                }
            }
        }
        if (tag.contains("roles")) {
            CompoundTag rolesTag = tag.getCompound("roles");
            for (String key : rolesTag.getAllKeys()) {
                data.roles.put(key, rolesTag.getString(key));
            }
        }
        if (tag.contains("commanders")) {
            CompoundTag cmds = tag.getCompound("commanders");
            for (String key : cmds.getAllKeys()) {
                net.minecraft.nbt.ListTag list = cmds.getList(key, 8);
                Set<String> set = data.commanders.computeIfAbsent(key, k -> new HashSet<>());
                set.clear();
                for (int i = 0; i < list.size(); i++) {
                    set.add(list.getString(i));
                }
            }
        }
        if (tag.contains("playerTeams")) {
            CompoundTag pTeams = tag.getCompound("playerTeams");
            for (String key : pTeams.getAllKeys()) {
                data.playerTeams.put(key, pTeams.getString(key));
            }
        }
        return data;
    }

    public static TeamRolesData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(TeamRolesData::load, TeamRolesData::new, "teamroles");
        }
        return new TeamRolesData();
    }
}