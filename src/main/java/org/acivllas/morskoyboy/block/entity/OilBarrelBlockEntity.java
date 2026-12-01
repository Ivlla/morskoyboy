package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;

public class OilBarrelBlockEntity extends BlockEntity {
    public OilBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.OIL_BARREL_ENTITY.get(), pos, state);
    }
}