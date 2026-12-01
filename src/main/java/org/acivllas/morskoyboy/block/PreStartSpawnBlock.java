// ==========================================
// FILE: PreStartSpawnBlock.java
// PATH: src/main/java/org/acivllas/morskoyboy/block/PreStartSpawnBlock.java
// ==========================================
package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.PlayerTeam;
import org.acivllas.morskoyboy.block.entity.PreStartSpawnBlockEntity;
import org.acivllas.morskoyboy.data.SpawnLocationsData;
import org.jetbrains.annotations.Nullable;

public class PreStartSpawnBlock extends BaseEntityBlock {
    public PreStartSpawnBlock(Properties properties) {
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
            String teamName = team != null ? team.getName().toLowerCase() : "lobby";
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof PreStartSpawnBlockEntity spawn) {
                spawn.setTeam(teamName);
            }
            SpawnLocationsData.get(level).setPreStartSpawn(teamName, pos);
            player.sendSystemMessage(Component.literal("§a[Лобби Спавн] Установлен для команды: " + teamName));
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            SpawnLocationsData.get(level).removePreStartSpawn(pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PreStartSpawnBlockEntity(pos, state);
    }
}