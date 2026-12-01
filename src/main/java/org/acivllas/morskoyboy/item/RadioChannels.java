package org.acivllas.morskoyboy.item;

import net.minecraft.server.level.ServerPlayer;
import org.acivllas.morskoyboy.data.TeamRolesData;

import java.util.List;

public final class RadioChannels {
    public static final String SELECTION = "morskoyboy_radio_channel";

    private RadioChannels() {}

    public record Member(String role, boolean captain, boolean commander) {
        public List<String> channels() {
            if (captain) return List.of("team", "commander_sailor", "commander_paratrooper", "commander_pilot");
            if (commander) return List.of(role, "captain");
            return List.of(role);
        }

        public boolean receives(String channel) {
            if (channel.equals("team")) return true;
            if (captain) return channel.equals("captain");
            return channel.equals(role) || (commander && channel.equals("commander_" + role));
        }
    }

    public static Member member(ServerPlayer player, TeamRolesData roles, String team) {
        String id = player.getStringUUID();
        String role = roles.getPlayerRole(id);
        return new Member(role, id.equals(roles.getCaptain(team)), roles.isCommander(team, role, id));
    }

    public static String label(String channel) {
        return switch (channel) {
            case "team" -> "Все";
            case "captain" -> "Капитан";
            case "pilot" -> "Пилоты";
            case "sailor" -> "Матросы";
            case "paratrooper" -> "Десант";
            case "commander_sailor" -> "Командир матросов";
            case "commander_paratrooper" -> "Командир десанта";
            case "commander_pilot" -> "Командир пилотов";
            default -> channel;
        };
    }
}
