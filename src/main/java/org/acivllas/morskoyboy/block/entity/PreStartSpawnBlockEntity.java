// ==========================================
// FILE: PreStartSpawnBlockEntity.java
// PATH: src/main/java/org/acivllas/morskoyboy/block/entity/PreStartSpawnBlockEntity.java
// ==========================================
package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;

public class PreStartSpawnBlockEntity extends BlockEntity {
    private String team = "";

    public PreStartSpawnBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.PRE_START_SPAWN_ENTITY.get(), pos, state);
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putString("team", team);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.team = tag.getString("team");
    }
}