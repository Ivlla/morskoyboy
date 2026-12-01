package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.scores.PlayerTeam;
import org.acivllas.morskoyboy.block.entity.PostStartSpawnBlockEntity;
import org.acivllas.morskoyboy.data.SpawnLocationsData;
import org.jetbrains.annotations.Nullable;

public class PostStartSpawnBlock extends BaseEntityBlock {
    public PostStartSpawnBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player) {
            PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (team != null) {
                String teamName = team.getName().toLowerCase();
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof PostStartSpawnBlockEntity spawn) {
                    spawn.setTeam(teamName);
                }
                SpawnLocationsData.get(level).setPostStartSpawn(teamName, pos);
                player.sendSystemMessage(Component.literal("§a[Спавн Боя] Установлен для команды: §e" + teamName.toUpperCase()));
            } else {
                player.sendSystemMessage(Component.literal("§c[Ошибка] Вы должны быть в команде (red/blue), чтобы привязать спавн боя!"));
            }
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && hand == InteractionHand.MAIN_HAND) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof PostStartSpawnBlockEntity spawn) {
                PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                if (player.isShiftKeyDown() && team != null) {
                    String teamName = team.getName().toLowerCase();
                    spawn.setTeam(teamName);
                    SpawnLocationsData.get(level).setPostStartSpawn(teamName, pos);
                    player.sendSystemMessage(Component.literal("§a[Спавн Боя] Перепривязан к команде: §e" + teamName.toUpperCase()));
                } else {
                    String currentTeam = spawn.getTeam().isEmpty() ? "Не привязана" : spawn.getTeam().toUpperCase();
                    player.sendSystemMessage(Component.literal("§6[Спавн Боя] Привязан к команде: §e" + currentTeam + " §7(Shift+ПКМ чтобы перепривязать к своей команде)"));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            SpawnLocationsData.get(level).removePostStartSpawn(pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PostStartSpawnBlockEntity(pos, state);
    }
}