package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.PlayerTeam;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.TeamBalancesData;

public class OreReceiverBlockEntity extends BlockEntity {
    private String attachedTeam = "";
    private int processingTicks = 0;
    private boolean isProcessing = false;
    private int pendingReward = 0;
    private static final int REQUIRED_TIME = 100;

    public OreReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.ORE_RECEIVER_ENTITY.get(), pos, state);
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

    public boolean startProcessing(int priceValue) {
        if (this.isProcessing) return false;
        if (this.attachedTeam.isEmpty()) return false;

        this.isProcessing = true;
        this.processingTicks = 0;
        this.pendingReward = priceValue;
        this.setChanged();

        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            level.playSound(null, worldPosition, SoundEvents.METAL_HIT, SoundSource.BLOCKS, 1.0F, 1.5F);
        }
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OreReceiverBlockEntity entity) {
        if (level.isClientSide) return;

        if (entity.isProcessing) {
            entity.processingTicks++;
            if (entity.processingTicks >= REQUIRED_TIME) {
                entity.isProcessing = false;
                entity.processingTicks = 0;
                entity.setChanged();

                level.sendBlockUpdated(pos, state, state, 3);
                level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);

                if (!entity.attachedTeam.isEmpty() && entity.pendingReward > 0) {
                    TeamBalancesData data = TeamBalancesData.get(level);
                    data.addBalance(entity.attachedTeam, entity.pendingReward);

                    if (level instanceof ServerLevel serverLevel) {
                        data.syncToTeam(serverLevel, entity.attachedTeam);
                    }

                    level.players().forEach(player -> {
                        PlayerTeam playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                        if (playerTeam != null && playerTeam.getName().toLowerCase().equals(entity.attachedTeam)) {
                            player.sendSystemMessage(Component.literal(
                                    "§a[Переработка] Руда успешно переработана! Бюджет отряда пополнен на §6$" + entity.pendingReward + "§a."
                            ));
                        }
                    });
                    entity.pendingReward = 0;
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putString("attachedTeam", attachedTeam);
        tag.putInt("processingTicks", processingTicks);
        tag.putBoolean("isProcessing", isProcessing);
        tag.putInt("pendingReward", pendingReward);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.attachedTeam = tag.getString("attachedTeam");
        this.processingTicks = tag.getInt("processingTicks");
        this.isProcessing = tag.getBoolean("isProcessing");
        this.pendingReward = tag.getInt("pendingReward");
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