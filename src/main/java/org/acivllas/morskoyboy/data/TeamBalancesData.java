package org.acivllas.morskoyboy.data;

import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.ClientboundTeamBalancePacket;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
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

    private record Deposit(String team, long due, int payout) {}
    private final List<Deposit> deposits = new ArrayList<>();

    public boolean invest(String team, int amount, InvestmentPlan plan, long now) {
        long payout = plan.payout(amount);
        if (amount <= 0 || amount > getBalance(team) || payout > Integer.MAX_VALUE) return false;
        deposits.add(new Deposit(team, now + plan.minutes * 60_000L, (int) payout));
        addBalance(team, -amount);
        return true;
    }

    public void payMatureDeposits(ServerLevel level, long now) {
        ListIterator<Deposit> entries = deposits.listIterator();
        while (entries.hasNext()) {
            Deposit deposit = entries.next();
            if (deposit.due > now) continue;
            int payment = Math.min(deposit.payout, Integer.MAX_VALUE - getBalance(deposit.team));
            if (payment == 0) continue;
            if (payment == deposit.payout) entries.remove();
            else entries.set(new Deposit(deposit.team, deposit.due, deposit.payout - payment));
            addBalance(deposit.team, payment);
            syncToTeam(level, deposit.team);
        }
    }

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

        level.getServer().getPlayerList().getPlayers().forEach(player -> {
            PlayerTeam playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (playerTeam != null && playerTeam.getName().toLowerCase().equals(teamLower)) {
                MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
            }
        });
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        balances.forEach((team, balance) -> tag.putInt(team, balance));
        ListTag saved = new ListTag();
        for (Deposit deposit : deposits) {
            CompoundTag entry = new CompoundTag();
            entry.putString("team", deposit.team);
            entry.putLong("due", deposit.due);
            entry.putInt("payout", deposit.payout);
            saved.add(entry);
        }
        tag.put("Investments", saved);
        return tag;
    }

    public static TeamBalancesData load(CompoundTag tag) {
        TeamBalancesData data = new TeamBalancesData();
        for (String team : data.balances.keySet()) {
            if (tag.contains(team)) {
                data.balances.put(team, tag.getInt(team));
            }
        }
        for (Tag item : tag.getList("Investments", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) item;
            data.deposits.add(new Deposit(entry.getString("team"), entry.getLong("due"), entry.getInt("payout")));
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