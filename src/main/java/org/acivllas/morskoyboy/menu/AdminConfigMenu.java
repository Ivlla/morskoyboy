package org.acivllas.morskoyboy.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.network.NetworkHooks;
import org.acivllas.morskoyboy.MorskoyBoy;

public class AdminConfigMenu extends AbstractContainerMenu {
    private final BlockPos pos;

    public AdminConfigMenu(int id, Inventory inventory, BlockPos pos) {
        super(MorskoyBoy.ADMIN_CONFIG_MENU.get(), id);
        this.pos = pos;
    }

    public AdminConfigMenu(int id, Inventory inventory, FriendlyByteBuf data) {
        this(id, inventory, data.readBlockPos());
    }

    public BlockPos getPos() { return pos; }

    @Override
    public boolean stillValid(Player player) {
        return (player.level().isClientSide || player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && serverPlayer.hasPermissions(2))
                && player.level().getBlockState(pos).is(MorskoyBoy.ADMIN_CONFIG_BLOCK.get())
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(Player player, int index) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    public static class Provider implements net.minecraft.world.MenuProvider {
        private final BlockPos pos;
        public Provider(BlockPos pos) { this.pos = pos; }
        @Override public Component getDisplayName() { return Component.literal("Пульт администратора"); }
        @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return new AdminConfigMenu(id, inventory, pos);
        }
    }
}
