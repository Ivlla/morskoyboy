package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.PlayerTeam;
import org.acivllas.morskoyboy.block.entity.DeliveryPadBlockEntity;
import org.acivllas.morskoyboy.data.DeliveryPadsData;
import org.jetbrains.annotations.Nullable;

public class DeliveryPadBlock extends BaseEntityBlock {
    public DeliveryPadBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof DeliveryPadBlockEntity pad) {
                String teamColor = "";
                if (!pad.getTeamColor().isEmpty()) {
                    teamColor = pad.getTeamColor().toLowerCase();
                } else if (placer instanceof Player player) {
                    PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                    if (team != null) {
                        teamColor = team.getName().toLowerCase();
                        pad.setTeamColor(teamColor);
                    }
                }

                if (!teamColor.isEmpty()) {
                    DeliveryPadsData.get(level).registerPad(pos, teamColor);
                }
            }
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            DeliveryPadsData.get(level).removePad(pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeliveryPadBlockEntity(pos, state);
    }
}