package org.acivllas.morskoyboy.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.data.TeamRolesData;
import org.acivllas.morskoyboy.util.RoleKitManager;

import java.util.function.Supplier;

public class ServerboundChooseRolePacket {
    private final String role;

    public ServerboundChooseRolePacket(String role) {
        this.role = role;
    }

    public static void encode(ServerboundChooseRolePacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.role);
    }

    public static ServerboundChooseRolePacket decode(FriendlyByteBuf buf) {
        return new ServerboundChooseRolePacket(buf.readUtf());
    }

    public static void handle(ServerboundChooseRolePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (team == null) return;

            String teamName = team.getName().toLowerCase();
            TeamRolesData rolesData = TeamRolesData.get(player.level());

            boolean success = rolesData.setPlayerRole(teamName, player.getUUID().toString(), msg.role);
            if (success) {
                RoleKitManager.updatePlayerInventory(player, msg.role);
                player.sendSystemMessage(Component.literal("§aВы успешно выбрали роль: §e" + msg.role.toUpperCase()));
                ServerboundPromoteCommanderPacket.syncCrewListToTeam(player, teamName, rolesData);
            } else {
                player.sendSystemMessage(Component.literal("§cЛимит для этой роли исчерпан. Пожалуйста, выберите другую."));
                int pilots = rolesData.getRoleCount(teamName, "pilot");
                int sailors = rolesData.getRoleCount(teamName, "sailor");
                org.acivllas.morskoyboy.MorskoyBoy.CHANNEL.send(
                        net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                        new ClientboundOpenRoleSelectionPacket(pilots, sailors)
                );
            }
        });
        ctx.get().setPacketHandled(true);
    }
}