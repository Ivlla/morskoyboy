package org.acivllas.morskoyboy.block.entity;

import org.acivllas.morskoyboy.data.OilFields;
import org.acivllas.morskoyboy.block.RepairStationBlock;
import org.acivllas.morskoyboy.block.FuseSocketBlock;
import net.minecraft.server.level.ServerLevel;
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
        if (level instanceof ServerLevel server &&
                getBlockState().getBlock() instanceof RepairStationBlock block) {
            OilFields.get(server).bindStation(worldPosition, rigId, block.system);
            server.scheduleTick(worldPosition, block, 1);
        }
        if (level != null && !level.isClientSide && getBlockState().getBlock() instanceof FuseSocketBlock socket)
            level.scheduleTick(worldPosition, socket, 1);
    }

    public int rigId() { return rigId; }

    public void setRigId(int id) {
        rigId = id;
        if (level instanceof ServerLevel server &&
                getBlockState().getBlock() instanceof RepairStationBlock block)
            OilFields.get(server).bindStation(worldPosition, rigId, block.system);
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
