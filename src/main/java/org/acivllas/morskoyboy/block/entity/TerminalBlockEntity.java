package org.acivllas.morskoyboy.block.entity;

import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.menu.TerminalMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TerminalBlockEntity extends BlockEntity implements MenuProvider {
    private static final Map<ResourceKey<Level>, Set<TerminalBlockEntity>> LOADED = new ConcurrentHashMap<>();
    private String teamName = "";

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName == null ? "" : teamName; setChanged(); }

    public static Collection<TerminalBlockEntity> getLoadedTerminals(ServerLevel level) {
        return LOADED.getOrDefault(level.dimension(), Collections.emptySet());
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) LOADED.computeIfAbsent(level.dimension(), key -> ConcurrentHashMap.newKeySet()).add(this);
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide) {
            Set<TerminalBlockEntity> terminals = LOADED.get(level.dimension());
            if (terminals != null) terminals.remove(this);
        }
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        tag.putString("teamName", teamName);
        super.saveAdditional(tag);
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        teamName = tag.getString("teamName");
    }
    public TerminalBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.TERMINAL_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Главный Терминал");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new TerminalMenu(containerId, playerInventory, this.worldPosition);
    }
}