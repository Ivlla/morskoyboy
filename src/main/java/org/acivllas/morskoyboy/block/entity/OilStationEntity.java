package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;

public class OilStationEntity extends BlockEntity {
    private int rigId;

    public OilStationEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.OIL_STATION_ENTITY.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide && getBlockState().getBlock() instanceof org.acivllas.morskoyboy.block.FuseSocketBlock socket)
            level.scheduleTick(worldPosition, socket, 1);
    }

    public int rigId() { return rigId; }

    public void setRigId(int id) {
        rigId = id;
        setChanged();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rigId = tag.getInt("rigId");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("rigId", rigId);
    }
}
