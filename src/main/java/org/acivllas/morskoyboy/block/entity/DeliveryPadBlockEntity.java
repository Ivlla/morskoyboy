package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;

public class DeliveryPadBlockEntity extends BlockEntity {
    private String teamColor = "";

    public DeliveryPadBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.DELIVERY_PAD_ENTITY.get(), pos, state);
    }

    public String getTeamColor() {
        return this.teamColor;
    }

    public void setTeamColor(String teamColor) {
        this.teamColor = teamColor;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putString("teamColor", teamColor);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.teamColor = tag.getString("teamColor");
    }
}