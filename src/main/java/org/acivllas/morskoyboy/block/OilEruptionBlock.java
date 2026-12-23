package org.acivllas.morskoyboy.block;

import net.minecraft.server.level.ServerPlayer;
import org.acivllas.morskoyboy.menu.RigMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.acivllas.morskoyboy.data.OilFields;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.entity.OilEruptionBlockEntity;
import org.jetbrains.annotations.Nullable;

public class OilEruptionBlock extends OilPointBlock {
    public OilEruptionBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            var fields = OilFields.get(server);
            long now = level.getGameTime();
            var field = fields.register(pos, state.is(MorskoyBoy.CENTRAL_RIG.get()), now);
            if (field.central) {
                RigMenu.open((ServerPlayer)player,
                        pos, field, RigMenu.MONITOR);
                return InteractionResult.CONSUME;
            }
            String status = field.active(now) ? "Бочек нефти: " + field.stock : "Требуется предохранитель";
            player.displayClientMessage(Component.literal(status + " | Владелец: "
                    + (field.owner.isEmpty() ? "нет" : field.owner)), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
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
