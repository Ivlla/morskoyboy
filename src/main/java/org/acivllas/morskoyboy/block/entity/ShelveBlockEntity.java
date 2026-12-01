package org.acivllas.morskoyboy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.data.TeamKitsData;
import org.acivllas.morskoyboy.menu.ShelveMenu;
import org.jetbrains.annotations.Nullable;

public class ShelveBlockEntity extends BlockEntity implements MenuProvider {
    private String attachedTeam = "";
    private boolean hasItems = false;

    public ShelveBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.SHELVE_ENTITY.get(), pos, state);
    }

    public String getAttachedTeam() {
        return attachedTeam;
    }

    public void setAttachedTeam(String team) {
        this.attachedTeam = team;
        this.setChanged();
    }

    public boolean hasItems() {
        return hasItems;
    }

    public void setHasItems(boolean hasItems) {
        if (this.hasItems != hasItems) {
            this.hasItems = hasItems;
            this.setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ShelveBlockEntity entity) {
        if (level.isClientSide) return;

        if (level.getGameTime() % 40 == 0 && !entity.attachedTeam.isEmpty()) {
            TeamKitsData data = TeamKitsData.get(level);
            boolean anyKits = false;
            for (ModConfigManager.KitDefinition kit : ModConfigManager.kitDefinitions) {
                if (data.getKitCount(entity.attachedTeam, kit.id) > 0) {
                    anyKits = true;
                    break;
                }
            }
            entity.setHasItems(anyKits);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Склад Наборов");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ShelveMenu(containerId, playerInventory, this.worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        tag.putString("attachedTeam", attachedTeam);
        tag.putBoolean("hasItems", hasItems);
        super.saveAdditional(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.attachedTeam = tag.getString("attachedTeam");
        this.hasItems = tag.getBoolean("hasItems");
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