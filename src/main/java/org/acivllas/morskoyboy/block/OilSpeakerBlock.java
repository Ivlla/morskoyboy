package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.entity.OilStationEntity;

/** A configurable remote loudspeaker for an oil rig. */
public class OilSpeakerBlock extends OilPointBlock {
    public OilSpeakerBlock(Properties properties) { super(properties); }

    @Override
    public void onRemove(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && level instanceof net.minecraft.server.level.ServerLevel server)
            org.acivllas.morskoyboy.data.OilFields.get(server).removeSpeaker(pos);
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OilStationEntity(pos, state);
    }
}