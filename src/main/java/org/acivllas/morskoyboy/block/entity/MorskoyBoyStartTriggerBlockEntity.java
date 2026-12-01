package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.GameStateData;

public class MorskoyBoyStartTriggerBlockEntity extends BlockEntity {
    private boolean active = false;

    public MorskoyBoyStartTriggerBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.START_TRIGGER_BLOCK_ENTITY.get(), pos, state);
    }

    public boolean isActive() {
        return active;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MorskoyBoyStartTriggerBlockEntity entity) {
        if (level.isClientSide) return;
        boolean serverActive = GameStateData.get(level).isGameStarted();
        if (entity.active != serverActive) {
            entity.active = serverActive;
            entity.setChanged();
            level.updateNeighborsAt(pos, state.getBlock());
        }
    }
}