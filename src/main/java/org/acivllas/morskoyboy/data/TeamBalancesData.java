package org.acivllas.morskoyboy.data;

import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.ClientboundTeamBalancePacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

public class TeamBalancesData extends SavedData {
    private final Map<String, Integer> balances = new HashMap<>();

    public TeamBalancesData() {
        balances.put("blue", 0);
        balances.put("red", 0);
        balances.put("yellow", 0);
        balances.put("purple", 0);
    }

    public int getBalance(String team) {
        return balances.getOrDefault(team.toLowerCase(), 0);
    }

    public void setBalance(String team, int amount) {
        balances.put(team.toLowerCase(), Math.max(0, amount));
        this.setDirty();
    }

    public void addBalance(String team, int amount) {
        setBalance(team, getBalance(team) + amount);
    }

    // Метод для синхронизации баланса со всеми онлайн-игроками команды в реальном времени
    public void syncToTeam(ServerLevel level, String team) {
        String teamLower = team.toLowerCase();
        int balance = this.getBalance(teamLower);
        ClientboundTeamBalancePacket packet = new ClientboundTeamBalancePacket(balance);

        level.players().forEach(player -> {
            PlayerTeam playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (playerTeam != null && playerTeam.getName().toLowerCase().equals(teamLower)) {
                MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
            }
        });
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        balances.forEach((team, balance) -> tag.putInt(team, balance));
        return tag;
    }

    public static TeamBalancesData load(CompoundTag tag) {
        TeamBalancesData data = new TeamBalancesData();
        for (String team : data.balances.keySet()) {
            if (tag.contains(team)) {
                data.balances.put(team, tag.getInt(team));
            }
        }
        return data;
    }

    public static TeamBalancesData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            DimensionDataStorage storage = serverLevel.getServer().overworld().getDataStorage();
            return storage.computeIfAbsent(TeamBalancesData::load, TeamBalancesData::new, "teambalances");
        }
        return new TeamBalancesData();
    }
}