package org.acivllas.morskoyboy.event;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Team;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.TeamRolesData;
import org.acivllas.morskoyboy.network.map.ClientboundSyncMapConfigPacket;
import org.acivllas.morskoyboy.network.map.ClientboundSyncMapPlayersPacket;
import org.acivllas.morskoyboy.network.map.MapPlayerDTO;

import org.acivllas.morskoyboy.network.map.OilMapPacket;
import org.acivllas.morskoyboy.data.OilFields;
import net.minecraft.server.level.ServerLevel;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = MorskoyBoy.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MapServerEvents {

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        MinecraftServer server = event.getServer();
        if (server == null || server.getTickCount() % 2 != 0) return; // 10 раз в сек

        List<ServerPlayer> allPlayers = server.getPlayerList().getPlayers();
        if (allPlayers.isEmpty()) return;

        TeamRolesData rolesData = TeamRolesData.get(server.overworld());

        List<MapPlayerDTO> dtoList = new ArrayList<>(allPlayers.size());
        for (ServerPlayer p : allPlayers) {
            Team team = p.getTeam();
            String teamName = team != null ? team.getName().toLowerCase().trim() : "neutral";
            String uuidStr = p.getUUID().toString();

            boolean isCaptain = uuidStr.equals(rolesData.getCaptain(teamName));
            String role = rolesData.getPlayerRole(uuidStr);
            boolean isCommander = rolesData.isCommander(teamName, role, uuidStr);

            dtoList.add(new MapPlayerDTO(
                    p.getScoreboardName(),
                    p.getUUID(),
                    p.getX(),
                    p.getZ(),
                    p.getYRot(),
                    teamName,
                    role,
                    isCaptain,
                    isCommander
            ));
        }

        ClientboundSyncMapPlayersPacket packet = new ClientboundSyncMapPlayersPacket(dtoList);
        MorskoyBoy.CHANNEL.send(PacketDistributor.ALL.noArg(), packet);
    }

    @SubscribeEvent
    public static void oilTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.getGameTime() % 20 != 0) return;
        OilFields fields = OilFields.get(level);
        fields.tick(level);
        var speakers = fields.all().stream().filter(f -> f.central && f.rigId() > 0)
                .flatMap(f -> fields.speakersFor(f.rigId()).stream().map(pos -> new OilMapPacket.Speaker(pos, f.rigId()))).toList();
        for (ServerPlayer viewer : level.players()) {
            String team = viewer.getTeam() == null ? "" : viewer.getTeam().getName();
            var markers = fields.all().stream()
                    .map(f -> new OilMapPacket.Marker(f, level.getGameTime(), team)).toList();
            MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                    new OilMapPacket(level.dimension().location(), markers, speakers));
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            org.acivllas.morskoyboy.data.MapConfigData.get(player.serverLevel()).syncToPlayer(player);
        }
    }
}