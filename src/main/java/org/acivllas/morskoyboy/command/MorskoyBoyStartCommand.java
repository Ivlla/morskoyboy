package org.acivllas.morskoyboy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.PacketDistributor;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.GameFlagsData;
import org.acivllas.morskoyboy.data.GameStateData;
import org.acivllas.morskoyboy.data.SpawnLocationsData;
import org.acivllas.morskoyboy.data.TeamRolesData;
import org.acivllas.morskoyboy.network.ClientboundOpenRoleSelectionPacket;

public class MorskoyBoyStartCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("morskoyboystart")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("active", BoolArgumentType.bool())
                        .executes(context -> {
                            boolean active = BoolArgumentType.getBool(context, "active");
                            CommandSourceStack source = context.getSource();
                            GameStateData.get(source.getLevel()).setGameStarted(active);
                            GameFlagsData.syncToAll(source.getLevel());

                            source.getLevel().players().forEach(player -> {
                                player.sendSystemMessage(Component.literal(
                                        active ? "§a[ИГРА] Сражение началось!" : "§c[ИГРА] Сражение остановлено."
                                ));
                            });

                            SpawnLocationsData spawnData = SpawnLocationsData.get(source.getLevel());
                            TeamRolesData rolesData = TeamRolesData.get(source.getLevel());

                            for (ServerPlayer player : source.getLevel().players()) {
                                PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                                String teamName = team != null ? team.getName().toLowerCase() : "";

                                if (active) {
                                    if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                                        player.setGameMode(GameType.SURVIVAL);
                                    }

                                    if (!teamName.isEmpty()) {
                                        BlockPos teamSpawn = spawnData.getPostStartSpawn(teamName);
                                        if (teamSpawn != null) {
                                            player.teleportTo(
                                                    source.getLevel(),
                                                    teamSpawn.getX() + 0.5,
                                                    teamSpawn.getY() + 1.0,
                                                    teamSpawn.getZ() + 0.5,
                                                    player.getYRot(),
                                                    player.getXRot()
                                            );
                                        } else {
                                            player.sendSystemMessage(Component.literal("§c[Внимание] Спавн-блок для команды " + teamName + " не установлен!"));
                                        }

                                        String uuidStr = player.getUUID().toString();
                                        String captainUuid = rolesData.getCaptain(teamName);

                                        if (!uuidStr.equals(captainUuid)) {
                                            int pilots = rolesData.getRoleCount(teamName, "pilot");
                                            int sailors = rolesData.getRoleCount(teamName, "sailor");
                                            MorskoyBoy.CHANNEL.send(
                                                    PacketDistributor.PLAYER.with(() -> player),
                                                    new ClientboundOpenRoleSelectionPacket(pilots, sailors)
                                            );
                                        } else {
                                            org.acivllas.morskoyboy.util.RoleKitManager.updateCaptainInventory(player);
                                        }
                                    }
                                } else {
                                    // При остановке возвращаем наблюдателей в выживание
                                    if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                                        player.setGameMode(GameType.SURVIVAL);
                                    }

                                    BlockPos preSpawn = !teamName.isEmpty() ? spawnData.getPreStartSpawn(teamName) : null;
                                    if (preSpawn == null) {
                                        preSpawn = spawnData.getPreStartSpawn("lobby");
                                    }
                                    if (preSpawn != null) {
                                        player.teleportTo(
                                                source.getLevel(),
                                                preSpawn.getX() + 0.5,
                                                preSpawn.getY() + 1.0,
                                                preSpawn.getZ() + 0.5,
                                                player.getYRot(),
                                                player.getXRot()
                                        );
                                    }
                                }
                            }
                            return 1;
                        })
                )
        );
    }
}