package org.acivllas.morskoyboy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.acivllas.morskoyboy.MorskoyBoy;

public class GivePadCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("givepad")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("team", StringArgumentType.word())
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> {
                                    String team = StringArgumentType.getString(context, "team");
                                    ServerPlayer player = EntityArgument.getPlayer(context, "player");
                                    return execute(context.getSource(), team, player);
                                })
                        )
                )
        );
    }

    private static int execute(CommandSourceStack source, String team, ServerPlayer player) {
        String teamLower = team.toLowerCase();
        if (!teamLower.equals("blue") && !teamLower.equals("red") && !teamLower.equals("yellow") && !teamLower.equals("purple")) {
            source.sendFailure(Component.literal("§cДоступные команды: blue, red, yellow, purple"));
            return 0;
        }

        ItemStack stack = new ItemStack(MorskoyBoy.DELIVERY_PAD.get());
        CompoundTag blockEntityTag = new CompoundTag();
        blockEntityTag.putString("teamColor", teamLower);
        stack.addTagElement("BlockEntityTag", blockEntityTag);

        // Устанавливаем красивое имя предмету
        stack.setHoverName(Component.literal("§aПлощадка Доставки (" + teamLower + ")"));

        player.getInventory().add(stack);
        source.sendSuccess(() -> Component.literal("§aВыдана площадка доставки для команды " + teamLower + " игроку " + player.getScoreboardName()), true);
        return 1;
    }
}