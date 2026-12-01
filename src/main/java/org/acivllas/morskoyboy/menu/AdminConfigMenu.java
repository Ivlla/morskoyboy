package org.acivllas.morskoyboy.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.acivllas.morskoyboy.MorskoyBoy;

public class AdminConfigMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final SimpleContainer configInventory = new SimpleContainer(27);

    public AdminConfigMenu(int id, Inventory inventory, BlockPos pos) {
        super(MorskoyBoy.ADMIN_CONFIG_MENU.get(), id);
        this.pos = pos;
        configInventory.startOpen(inventory.player);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(configInventory, col + row * 9, 12 + col * 18, 30 + row * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, 12 + col * 18, 104 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, 12 + col * 18, 162));
    }

    public AdminConfigMenu(int id, Inventory inventory, FriendlyByteBuf data) {
        this(id, inventory, data.readBlockPos());
    }

    public BlockPos getPos() { return pos; }
    public SimpleContainer getConfigInventory() { return configInventory; }

    @Override public boolean stillValid(Player player) {
        return (player.level().isClientSide || player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && serverPlayer.hasPermissions(2))
                && player.level().getBlockState(pos).is(MorskoyBoy.ADMIN_CONFIG_BLOCK.get())
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 27) {
                if (!moveItemStackTo(stack, 27, slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 27, false)) return ItemStack.EMPTY;
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        }
        return result;
    }

    @Override public void removed(Player player) {
        super.removed(player);
        configInventory.stopOpen(player);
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
