package org.acivllas.morskoyboy.block;

import net.minecraft.server.level.ServerPlayer;
import org.acivllas.morskoyboy.menu.RigMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.entity.OilStationEntity;
import org.acivllas.morskoyboy.data.OilFields;
import org.acivllas.morskoyboy.item.OilBarrelItem;

public class OilStationBlock extends OilPointBlock {
    public OilStationBlock(Properties properties) { super(properties); }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OilStationEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (FuseSocketBlock.isUpper(state)) pos = pos.below();
        boolean socket = state.is(MorskoyBoy.FUSE_SOCKET.get());
        var item = MorskoyBoy.OIL_BARREL_ITEM.get();
        var held = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && !socket && !held.is(item) && player.getOffhandItem().is(item))
            return InteractionResult.PASS;
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof OilStationEntity station) {
            var fields = OilFields.get(server);
            var field = fields.findById(station.rigId());

            String message;
            if (field == null) {
                message = station.rigId() == 0 ? "Укажите ID вышки в настройках" : "Вышка с таким ID не найдена";
            } else if (socket) {
                if (!field.central) message = "Для предохранителя укажите ID центральной вышки";
                else {
                    RigMenu.open((ServerPlayer)player,
                            pos, field, RigMenu.CABINET);
                    return InteractionResult.CONSUME;
                }
            } else if (field.central && field.charge() == 0) message = "Вышка выключена";
            else if (!held.is(item) || OilBarrelItem.hasLava(held)) message = "Возьмите пустую бочку";
            else if (player.getTeam() == null || !field.owner.equals(player.getTeam().getName())) message = "Сначала захватите вышку";
            else if (field.stock <= 0) message = "Запас нефти пока пуст";
            else {
                fields.collect(field);
                OilBarrelItem.setLava(held, true);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1, 1);
                message = "Бочка наполнена";
            }
            player.displayClientMessage(Component.literal(message), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
