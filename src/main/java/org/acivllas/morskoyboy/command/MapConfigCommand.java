package org.acivllas.morskoyboy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.acivllas.morskoyboy.data.MapConfigData;

public class MapConfigCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var sizeNode = Commands.literal("size")
                .then(Commands.argument("size", IntegerArgumentType.integer(10, 50000))
                        .executes(context -> {
                            int size = IntegerArgumentType.getInteger(context, "size");
                            CommandSourceStack source = context.getSource();
                            ServerLevel level = source.getLevel();

                            MapConfigData data = MapConfigData.get(level);
                            data.setSizeBlocks(size);
                            data.syncToAll(level);

                            source.sendSuccess(() -> Component.literal("§a[Карта] Размер тактической карты установлен: §e" + size + "x" + size + " §aблоков."), true);
                            return 1;
                        }));

        var centreNode = Commands.literal("centre")
                .then(Commands.argument("x", IntegerArgumentType.integer())
                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                .executes(context -> {
                                    int x = IntegerArgumentType.getInteger(context, "x");
                                    int z = IntegerArgumentType.getInteger(context, "z");
                                    CommandSourceStack source = context.getSource();
                                    ServerLevel level = source.getLevel();

                                    MapConfigData data = MapConfigData.get(level);
                                    data.setCenter(x, z);
                                    data.syncToAll(level);

                                    source.sendSuccess(() -> Component.literal("§a[Карта] Центр тактической карты установлен: §eX=" + x + ", Z=" + z), true);
                                    return 1;
                                })));

        var centerNode = Commands.literal("center")
                .then(Commands.argument("x", IntegerArgumentType.integer())
                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                .executes(context -> {
                                    int x = IntegerArgumentType.getInteger(context, "x");
                                    int z = IntegerArgumentType.getInteger(context, "z");
                                    CommandSourceStack source = context.getSource();
                                    ServerLevel level = source.getLevel();

                                    MapConfigData data = MapConfigData.get(level);
                                    data.setCenter(x, z);
                                    data.syncToAll(level);

                                    source.sendSuccess(() -> Component.literal("§a[Карта] Центр тактической карты установлен: §eX=" + x + ", Z=" + z), true);
                                    return 1;
                                })));

        dispatcher.register(Commands.literal("morskoyboy")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                        .then(Commands.literal("map")
                                .then(sizeNode)
                                .then(centreNode)
                                .then(centerNode)
                        )
                )
        );
    }
}