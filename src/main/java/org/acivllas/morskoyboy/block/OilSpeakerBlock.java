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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OilStationEntity(pos, state);
    }
}