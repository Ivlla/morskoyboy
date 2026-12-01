package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;

public class OilEruptionBlockEntity extends BlockEntity {
    // 5 минут = 5 * 60 секунд * 20 тиков = 6000 тиков
    public static final int REFILL_TICKS = 6000;
    private int cooldownTicks = 0;

    public OilEruptionBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.OIL_ERUPTION_ENTITY.get(), pos, state);
    }

    public boolean hasOil() {
        return this.cooldownTicks <= 0;
    }

    public int getCooldownTicks() {
        return this.cooldownTicks;
    }

    public void takeOil() {
        this.cooldownTicks = REFILL_TICKS;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OilEruptionBlockEntity entity) {
        if (level.isClientSide) return;

        if (entity.cooldownTicks > 0) {
            entity.cooldownTicks--;
            entity.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putInt("cooldownTicks", this.cooldownTicks);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.cooldownTicks = tag.getInt("cooldownTicks");
    }
}