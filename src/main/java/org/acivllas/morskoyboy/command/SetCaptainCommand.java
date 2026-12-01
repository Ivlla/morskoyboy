package org.acivllas.morskoyboy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.acivllas.morskoyboy.data.TeamRolesData;

public class SetCaptainCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var command = Commands.literal("setcaptain")
                .requires(source -> source.hasPermission(2)) // Требуются права оператора
                .then(Commands.argument("team", StringArgumentType.word())
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> {
                                    String team = StringArgumentType.getString(context, "team");
                                    ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                    return execute(context.getSource(), team, player);
                                })
                        )
                );

        dispatcher.register(command);
        // Регистрация альтернативного написания, запрошенного вами
        dispatcher.register(Commands.literal("setcapitan")
                .requires(source -> source.hasPermission(2))
                .redirect(dispatcher.register(command))
        );
    }

    private static int execute(CommandSourceStack source, String team, ServerPlayer player) {
        String teamLower = team.toLowerCase();
        if (!teamLower.equals("blue") && !teamLower.equals("red") && !teamLower.equals("yellow") && !teamLower.equals("purple")) {
            source.sendFailure(Component.literal("§cНеверная команда! Доступные варианты: blue, red, yellow, purple."));
            return 0;
        }

        TeamRolesData data = TeamRolesData.get(source.getLevel());
        data.setCaptain(teamLower, player.getUUID().toString());

        org.acivllas.morskoyboy.util.RoleKitManager.updateCaptainInventory(player);

        source.sendSuccess(() -> Component.literal("§aИгрок " + player.getScoreboardName() + " назначен капитаном команды " + teamLower + "!"), true);
        player.sendSystemMessage(Component.literal("§aВы были назначены капитаном команды " + teamLower + "!"));
        return 1;
    }
}