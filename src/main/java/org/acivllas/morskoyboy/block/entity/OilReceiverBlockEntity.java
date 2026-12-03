package org.acivllas.morskoyboy.block.entity;

import net.minecraft.server.level.ServerLevel;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.TeamBalancesData;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.scores.PlayerTeam;

public class OilReceiverBlockEntity extends BlockEntity {
    private String attachedTeam = "";
    private int processingTicks = 0;
    private boolean isProcessing = false;
    private static final int REQUIRED_TIME = 600;


    public OilReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.OIL_RECEIVER_ENTITY.get(), pos, state);
    }

    public String getAttachedTeam() {
        return this.attachedTeam;
    }

    public void setAttachedTeam(String team) {
        this.attachedTeam = team;
        this.setChanged();
    }

    public boolean isProcessing() {
        return this.isProcessing;
    }

    public boolean startProcessing() {
        if (this.isProcessing) return false;
        if (this.attachedTeam.isEmpty()) return false;

        this.isProcessing = true;
        this.processingTicks = 0;
        this.setChanged();

        if (level != null) {
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(BlockStateProperties.LIT, true));
            level.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OilReceiverBlockEntity entity) {
        if (level.isClientSide) return;

        if (entity.isProcessing) {
            if (!state.getValue(BlockStateProperties.LIT))
                level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.LIT, true));
            entity.processingTicks++;
            if (entity.processingTicks >= REQUIRED_TIME) {
                entity.isProcessing = false;
                entity.processingTicks = 0;
                entity.setChanged();

                level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.LIT, false));
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);

                if (!entity.attachedTeam.isEmpty()) {
                    TeamBalancesData data = TeamBalancesData.get(level);
                    int oilValue = Math.max(0, org.acivllas.morskoyboy.config.WorldEventConfig.settings.oilBarrelPrice);
                    data.addBalance(entity.attachedTeam, oilValue);

                    if (level instanceof ServerLevel serverLevel) {
                        data.syncToTeam(serverLevel, entity.attachedTeam);
                    }

                    level.players().forEach(player -> {
                        PlayerTeam playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                        if (playerTeam != null && playerTeam.getName().toLowerCase().equals(entity.attachedTeam)) {
                            player.sendSystemMessage(Component.literal(
                                    "§a[Переработка] Баррель нефти успешно переработан! Счет команды пополнен на §6$" + org.acivllas.morskoyboy.config.WorldEventConfig.settings.oilBarrelPrice + "§a."
                            ));
                        }
                    });
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putString("attachedTeam", attachedTeam);
        tag.putInt("processingTicks", processingTicks);
        tag.putBoolean("isProcessing", isProcessing);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.attachedTeam = tag.getString("attachedTeam");
        this.processingTicks = tag.getInt("processingTicks");
        this.isProcessing = tag.getBoolean("isProcessing");
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
