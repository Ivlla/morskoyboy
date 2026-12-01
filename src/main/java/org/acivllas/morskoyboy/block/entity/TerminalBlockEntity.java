package org.acivllas.morskoyboy.block.entity;

import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.menu.TerminalMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TerminalBlockEntity extends BlockEntity implements MenuProvider {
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