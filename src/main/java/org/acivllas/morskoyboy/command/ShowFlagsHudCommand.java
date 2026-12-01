package org.acivllas.morskoyboy.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.ClientboundSetFlagsHudPacket;

public final class ShowFlagsHudCommand {
    private ShowFlagsHudCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("showflagshud")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                            new ClientboundSetFlagsHudPacket(true));
                    context.getSource().sendSuccess(() -> Component.literal("§aПанель точек включена."), false);
                    return 1;
                })
                .then(Commands.literal("hide")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                                    new ClientboundSetFlagsHudPacket(false));
                            context.getSource().sendSuccess(() -> Component.literal("§eПанель точек скрыта."), false);
                            return 1;
                        })));
    }
}
