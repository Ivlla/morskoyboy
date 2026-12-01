package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.data.TeamRolesData;
import org.acivllas.morskoyboy.util.RoleKitManager;

import java.util.UUID;
import java.util.function.Supplier;

public class ServerboundSetRolePacket {
    private final String targetUuid;
    private final String role;

    public ServerboundSetRolePacket(String targetUuid, String role) {
        this.targetUuid = targetUuid;
        this.role = role;
    }

    public static void encode(ServerboundSetRolePacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.targetUuid);
        buf.writeUtf(msg.role);
    }

    public static ServerboundSetRolePacket decode(FriendlyByteBuf buf) {
        return new ServerboundSetRolePacket(buf.readUtf(), buf.readUtf());
    }

    public static void handle(ServerboundSetRolePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            PlayerTeam team = sender.getScoreboard().getPlayersTeam(sender.getScoreboardName());
            if (team == null) return;

            String teamName = team.getName().toLowerCase();
            TeamRolesData rolesData = TeamRolesData.get(sender.level());

            if (sender.getUUID().toString().equals(rolesData.getCaptain(teamName))) {
                boolean success = rolesData.setPlayerRole(teamName, msg.targetUuid, msg.role);
                if (success) {
                    ServerPlayer target = sender.server.getPlayerList().getPlayer(UUID.fromString(msg.targetUuid));
                    if (target != null) {
                        // Очистка старых предметов и выдача новых (включая чистую рацию)
                        RoleKitManager.updatePlayerInventory(target, msg.role);
                        target.sendSystemMessage(Component.literal("§aКапитан установил вам новую роль: §e" + msg.role.toUpperCase()));
                    }
                    ServerboundPromoteCommanderPacket.syncCrewListToTeam(sender, teamName, rolesData);
                } else {
                    sender.sendSystemMessage(Component.literal("§cПревышен лимит (5 игроков) на роль " + msg.role.toUpperCase() + "!"));
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}