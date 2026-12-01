package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.data.TeamRolesData;
import org.acivllas.morskoyboy.util.RoleKitManager;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class ServerboundPromoteCommanderPacket {
    private final String targetUuid;

    public ServerboundPromoteCommanderPacket(String targetUuid) {
        this.targetUuid = targetUuid;
    }

    public static void encode(ServerboundPromoteCommanderPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.targetUuid);
    }

    public static ServerboundPromoteCommanderPacket decode(FriendlyByteBuf buf) {
        return new ServerboundPromoteCommanderPacket(buf.readUtf());
    }

    public static void handle(ServerboundPromoteCommanderPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            PlayerTeam team = sender.getScoreboard().getPlayersTeam(sender.getScoreboardName());
            if (team == null) return;

            String teamName = team.getName().toLowerCase();
            TeamRolesData rolesData = TeamRolesData.get(sender.level());

            if (sender.getUUID().toString().equals(rolesData.getCaptain(teamName))) {
                String role = rolesData.getPlayerRole(msg.targetUuid);
                rolesData.toggleCommander(teamName, role, msg.targetUuid);

                ServerPlayer targetPlayer = sender.server.getPlayerList().getPlayer(UUID.fromString(msg.targetUuid));
                if (targetPlayer != null) {
                    // Перевыдаем весь инвентарь игрока (это автоматически обновит/заменит рацию на командирскую/обычную)
                    RoleKitManager.updatePlayerInventory(targetPlayer, role);

                    if (rolesData.isCommander(teamName, role, msg.targetUuid)) {
                        targetPlayer.sendSystemMessage(Component.literal("§aВы были назначены командиром класса " + role.toUpperCase() + " и получили Рацию!"));
                    } else {
                        targetPlayer.sendSystemMessage(Component.literal("§cВы были сняты с должности командира! Ваша командная рация заменена на обычную."));
                    }
                }

                syncCrewListToTeam(sender, teamName, rolesData);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static void syncCrewListToTeam(ServerPlayer player, String teamName, TeamRolesData rolesData) {
        List<ClientboundCrewListPacket.CrewMember> members = new ArrayList<>();

        player.server.getPlayerList().getPlayers().forEach(p -> {
            PlayerTeam t = p.getScoreboard().getPlayersTeam(p.getScoreboardName());
            if (t != null && t.getName().toLowerCase().equals(teamName)) {
                String uuidStr = p.getUUID().toString();
                String role = rolesData.getPlayerRole(uuidStr);
                boolean isCaptain = uuidStr.equals(rolesData.getCaptain(teamName));
                boolean isCommander = rolesData.isCommander(teamName, role, uuidStr);
                members.add(new ClientboundCrewListPacket.CrewMember(p.getScoreboardName(), uuidStr, role, isCaptain, isCommander));
            }
        });

        ClientboundCrewListPacket packet = new ClientboundCrewListPacket(members);

        player.server.getPlayerList().getPlayers().forEach(p -> {
            PlayerTeam t = p.getScoreboard().getPlayersTeam(p.getScoreboardName());
            if (t != null && t.getName().toLowerCase().equals(teamName)) {
                org.acivllas.morskoyboy.MorskoyBoy.CHANNEL.send(
                        net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), packet);
            }
        });
    }
}