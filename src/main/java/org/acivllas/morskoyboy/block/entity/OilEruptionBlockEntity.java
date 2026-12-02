package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.OilFields;

public class OilEruptionBlockEntity extends BlockEntity {
    public OilEruptionBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.OIL_ERUPTION_ENTITY.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) {
            OilFields.get(server).register(worldPosition, getBlockState().is(MorskoyBoy.CENTRAL_RIG.get()), server.getGameTime());
        }
    }
}
