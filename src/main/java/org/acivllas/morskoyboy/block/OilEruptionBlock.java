package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import org.acivllas.morskoyboy.data.OilFields;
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
        ItemStack held = player.getItemInHand(hand);
        ItemStack offhand = player.getOffhandItem();
        if (hand == InteractionHand.MAIN_HAND && !isRigItem(held) && isRigItem(offhand)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            var fields = OilFields.get(server);
            long now = level.getGameTime();
            var field = fields.register(pos, state.is(MorskoyBoy.CENTRAL_RIG.get()), now);
            if (!field.active(now)) {
                if (held.is(MorskoyBoy.RIG_FUSE.get())) {
                    fields.power(field, now);
                    if (!player.isCreative()) held.shrink(1);
                    player.displayClientMessage(Component.literal("Центральная вышка запущена на 5 минут"), true);
                } else {
                    player.displayClientMessage(Component.literal("Для запуска нужен предохранитель"), true);
                }
            } else if (held.is(MorskoyBoy.OIL_BARREL_ITEM.get()) && !OilBarrelItem.hasLava(held)) {
                if (player.getTeam() == null || !field.owner.equals(player.getTeam().getName())) {
                    player.displayClientMessage(Component.literal("Сначала захватите вышку"), true);
                } else if (field.stock == 0) {
                    player.displayClientMessage(Component.literal("Запас нефти пока пуст"), true);
                } else {
                    fields.collect(field);
                    OilBarrelItem.setLava(held, true);
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1, 1);
                }
            } else {
                player.displayClientMessage(Component.literal("Владелец: " + (field.owner.isEmpty() ? "нет" : field.owner)
                        + " | Бочек нефти: " + field.stock), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean isRigItem(ItemStack stack) {
        return stack.is(MorskoyBoy.RIG_FUSE.get()) || stack.is(MorskoyBoy.OIL_BARREL_ITEM.get());
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && level instanceof ServerLevel server)
            OilFields.get(server).remove(pos);
        super.onRemove(state, level, pos, next, moving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OilEruptionBlockEntity(pos, state);
    }

}
