package org.acivllas.morskoyboy.block;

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
        var item = socket ? MorskoyBoy.RIG_FUSE.get() : MorskoyBoy.OIL_BARREL_ITEM.get();
        var held = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && !held.is(item) && player.getOffhandItem().is(item))
            return InteractionResult.PASS;
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof OilStationEntity station) {
            var fields = OilFields.get(server);
            var field = fields.findById(station.rigId());
            long now = level.getGameTime();
            String message;
            if (field == null) {
                message = station.rigId() == 0 ? "Укажите ID вышки в настройках" : "Вышка с таким ID не найдена";
            } else if (socket) {
                if (!field.central) message = "Для предохранителя укажите ID центральной вышки";
                else if (field.active(now)) message = "Вышка уже работает: осталось " + field.fuseSecondsLeft(now) + " с";
                else if (!held.is(item)) message = "Вставьте предохранитель";
                else {
                    fields.power(field, now);
                    var sources = new java.util.ArrayList<>(fields.speakersFor(field.rigId()));
                    sources.add(field.pos);
                    sources.add(pos);
                    for (var listener : server.players()) {
                        BlockPos nearest = java.util.Collections.min(sources, java.util.Comparator.comparingDouble(
                                source -> source.distToCenterSqr(listener.position())));
                        if (nearest.closerToCenterThan(listener.position(), 96)) {
                            listener.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(
                                    MorskoyBoy.OIL_RIG_START.getHolder().orElseThrow(), SoundSource.BLOCKS,
                                    nearest.getX() + 0.5, nearest.getY() + 0.5, nearest.getZ() + 0.5,
                                    1, 1, server.random.nextLong()));
                        }
                    }
                    if (!player.isCreative()) held.shrink(1);
                    message = "Центральная вышка запущена на 5 минут";
                }
            } else if (!field.active(now)) message = "Вышка выключена";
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
