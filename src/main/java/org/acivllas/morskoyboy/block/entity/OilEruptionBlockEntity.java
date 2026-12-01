package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.WorldEventConfig;

public class OilEruptionBlockEntity extends BlockEntity {
    public static final int REFILL_TICKS = 6000;
    private int cooldownTicks = 0;
    private long nextEruptionTick = -1L;

    public OilEruptionBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.OIL_ERUPTION_ENTITY.get(), pos, state);
    }

    public boolean hasOil() { return this.cooldownTicks <= 0; }
    public int getCooldownTicks() { return this.cooldownTicks; }

    public void takeOil() {
        this.cooldownTicks = REFILL_TICKS;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OilEruptionBlockEntity entity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;

        if (entity.cooldownTicks > 0) {
            entity.cooldownTicks--;
            entity.setChanged();
        }

        long interval = (long) WorldEventConfig.settings.eruptionIntervalMinutes * 60L * 20L;
        if (entity.nextEruptionTick < 0L) {
            entity.nextEruptionTick = level.getGameTime() + interval;
            entity.setChanged();
            return;
        }

        if (level.getGameTime() >= entity.nextEruptionTick) {
            entity.nextEruptionTick = level.getGameTime() + interval;
            entity.setChanged();

            serverLevel.getServer().getPlayerList().getPlayers().forEach(player ->
                    player.sendSystemMessage(Component.literal("§c§l[ИЗВЕРЖЕНИЕ] §6Нефтяная скважина извергается! Берегитесь лавы!")));

            BlockPos lavaPos = pos.above();
            if (level.getBlockState(lavaPos).isAir() || level.getBlockState(lavaPos).canBeReplaced()) {
                level.setBlockAndUpdate(lavaPos, Blocks.LAVA.defaultBlockState());
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putInt("cooldownTicks", this.cooldownTicks);
        tag.putLong("nextEruptionTick", this.nextEruptionTick);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.cooldownTicks = tag.getInt("cooldownTicks");
        this.nextEruptionTick = tag.contains("nextEruptionTick") ? tag.getLong("nextEruptionTick") : -1L;
    }
}