package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.block.entity.SupplyDropBlockEntity;
import org.jetbrains.annotations.Nullable;

public class SupplyDropBlock extends BaseEntityBlock {
    public SupplyDropBlock(Properties properties) { super(properties); }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Nullable
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SupplyDropBlockEntity(pos, state);
    }
}
