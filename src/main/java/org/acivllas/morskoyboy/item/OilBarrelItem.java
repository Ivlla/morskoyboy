package org.acivllas.morskoyboy.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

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

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player != null && !hasLava(stack)) {
            // Если бочка пустая, проверяем, не кликаем ли мы по источнику лавы
            BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos hitPos = hit.getBlockPos();
                BlockState hitState = level.getBlockState(hitPos);
                if (hitState.getFluidState().is(Fluids.LAVA)) {
                    // Возвращаем PASS, чтобы управление перешло в метод use() для набора жидкости
                    return InteractionResult.PASS;
                }
            }
        }

        // Во всех остальных случаях (клик по твердому блоку) ставим бочку как блок на землю
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        // Набирать лаву можно только в пустую бочку
        if (!hasLava(itemstack)) {
            BlockHitResult blockhitresult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (blockhitresult.getType() == HitResult.Type.BLOCK) {
                BlockPos blockpos = blockhitresult.getBlockPos();
                BlockState blockstate = level.getBlockState(blockpos);

                if (blockstate.getFluidState().is(Fluids.LAVA) && blockstate.getBlock() instanceof BucketPickup bucketpickup) {
                    if (blockstate.getFluidState().isSource()) {
                        bucketpickup.pickupBlock(level, blockpos, blockstate);
                        player.awardStat(Stats.ITEM_USED.get(this));
                        level.playSound(player, blockpos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
                        setLava(itemstack, true);
                        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
                    }
                }
            }
        }

        return InteractionResultHolder.pass(itemstack);
    }
}