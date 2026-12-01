package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.SpawnLocationsData;

public class PostStartSpawnBlockEntity extends BlockEntity {
    private String team = "";

    public PostStartSpawnBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.POST_START_SPAWN_ENTITY.get(), pos, state);
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team.toLowerCase().trim();
        this.setChanged();
        if (this.level != null && !this.level.isClientSide && !this.team.isEmpty()) {
            SpawnLocationsData.get(this.level).setPostStartSpawn(this.team, this.worldPosition);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && !this.level.isClientSide && !this.team.isEmpty()) {
            SpawnLocationsData.get(this.level).setPostStartSpawn(this.team, this.worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putString("team", team);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.team = tag.getString("team").toLowerCase().trim();
    }
}