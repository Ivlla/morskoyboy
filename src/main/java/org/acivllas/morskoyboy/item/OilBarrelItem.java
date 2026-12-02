package org.acivllas.morskoyboy.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class OilBarrelItem extends BlockItem {
    public OilBarrelItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static boolean hasLava(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("has_lava");
    }

    public static void setLava(ItemStack stack, boolean hasLava) {
        stack.getOrCreateTag().putBoolean("has_lava", hasLava);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return hasLava(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return 13;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x00FF00; // Зеленый цвет индикатора
    }

}
