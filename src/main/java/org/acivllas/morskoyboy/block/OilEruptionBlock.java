package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.entity.OilEruptionBlockEntity;
import org.acivllas.morskoyboy.item.OilBarrelItem;
import org.jetbrains.annotations.Nullable;

public class OilEruptionBlock extends BaseEntityBlock {
    public OilEruptionBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack heldItem = player.getItemInHand(hand);

        // Проверяем, держит ли игрок бочку для нефти
        if (heldItem.is(MorskoyBoy.OIL_BARREL_ITEM.get()) || heldItem.is(MorskoyBoy.OIL_BARREL.get().asItem())) {
            // Если бочка уже полная
            if (OilBarrelItem.hasLava(heldItem)) {
                if (!level.isClientSide) {
                    player.sendSystemMessage(Component.literal("§c[Скважина] Ваша бочка уже наполнена нефтью!"));
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }

            if (!level.isClientSide) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof OilEruptionBlockEntity eruption) {
                    if (eruption.hasOil()) {
                        eruption.takeOil();

                        if (!player.isCreative()) {
                            if (heldItem.getCount() == 1) {
                                OilBarrelItem.setLava(heldItem, true);
                            } else {
                                heldItem.shrink(1);
                                ItemStack filledBarrel = new ItemStack(MorskoyBoy.OIL_BARREL_ITEM.get());
                                OilBarrelItem.setLava(filledBarrel, true);
                                if (!player.getInventory().add(filledBarrel)) {
                                    player.drop(filledBarrel, false);
                                }
                            }
                        }

                        level.playSound(null, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
                        player.sendSystemMessage(Component.literal("§a[Скважина] Вы успешно наполнили бочку нефтью!"));
                    } else {
                        int remainingSec = eruption.getCooldownTicks() / 20;
                        int mins = remainingSec / 60;
                        int secs = remainingSec % 60;
                        player.sendSystemMessage(Component.literal(
                                String.format("§c[Скважина] Нефть еще не накопилась! Ожидание: §e%02d:%02d", mins, secs)
                        ));
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OilEruptionBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, MorskoyBoy.OIL_ERUPTION_ENTITY.get(), OilEruptionBlockEntity::tick);
    }
}