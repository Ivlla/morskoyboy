package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.PlayerTeam;
import org.acivllas.morskoyboy.block.entity.TeamFlagBlockEntity;
import org.acivllas.morskoyboy.data.GameFlagsData;
import org.acivllas.morskoyboy.data.GameStateData;
import org.jetbrains.annotations.Nullable;

public class TeamFlagBlock extends BaseEntityBlock {
    public TeamFlagBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    // Ускоряем разрушение флага при использовании кирки
    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        ItemStack held = player.getMainHandItem();
        float destroySpeed = player.getDestroySpeed(state);

        if (held.getItem() instanceof PickaxeItem) {
            float toolSpeed = held.getDestroySpeed(state);
            if (toolSpeed <= 1.0F) {
                destroySpeed = 8.0F; // Базовая скорость если нет тега
            } else {
                destroySpeed = toolSpeed;
            }
        }

        float hardness = state.getDestroySpeed(level, pos);
        if (hardness <= 0.0F) return 0.0F;

        return destroySpeed / hardness / 30.0F;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TeamFlagBlockEntity flagEntity) {
                String teamColor = "";
                if (placer instanceof Player player) {
                    PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                    if (team != null) {
                        teamColor = team.getName().toLowerCase().trim();
                        flagEntity.setFlagTeam(teamColor);
                    }
                }

                if (teamColor.equals("red") || teamColor.equals("blue")) {
                    GameFlagsData.get(level).registerFlag(pos, teamColor);
                    GameFlagsData.syncToAll((ServerLevel) level);
                } else {
                    if (placer instanceof Player player) {
                        player.sendSystemMessage(Component.literal("§c[Ошибка] Точку можно установить, только находясь в команде red или blue!"));
                    }
                }
            }
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TeamFlagBlockEntity flagEntity) {
                String brokenTeam = flagEntity.getFlagTeam();

                GameFlagsData flagsData = GameFlagsData.get(level);
                flagsData.removeFlag(pos);
                GameFlagsData.syncToAll((ServerLevel) level);

                if (GameStateData.get(level).isGameStarted()) {
                    int remainingRed = flagsData.getRedFlagsCount();
                    int remainingBlue = flagsData.getBlueFlagsCount();

                    if (remainingRed == 0 || remainingBlue == 0) {
                        String winnerColorSymbol = remainingRed == 0 ? "§9" : "§c";
                        Component title = Component.literal(winnerColorSymbol + (remainingRed == 0 ? "СИНЯЯ" : "КРАСНАЯ") + " КОМАНДА ПОБЕДИЛА!");
                        Component subtitle = Component.literal("Все точки противника уничтожены");
                        ((ServerLevel) level).players().forEach(player -> {
                            player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 100, 20));
                            player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
                            player.connection.send(new ClientboundSetTitleTextPacket(title));
                        });

                        GameStateData.get(level).setGameStarted(false);
                        GameFlagsData.syncToAll((ServerLevel) level);
                    } else {
                        String flagTeamName = brokenTeam.equals("red") ? "§cКРАСНАЯ" : "§9СИНЯЯ";
                        level.players().forEach(player -> {
                            player.sendSystemMessage(Component.literal(
                                    "§c[Игра] Уничтожена " + flagTeamName + " §cТОЧКА! Осталось точек: " +
                                            "Красных: §c" + remainingRed + " §f| Синих: §9" + remainingBlue
                            ));
                        });
                    }
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TeamFlagBlockEntity(pos, state);
    }
}