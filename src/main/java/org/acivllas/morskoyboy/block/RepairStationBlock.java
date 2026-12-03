package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.acivllas.morskoyboy.block.entity.OilStationEntity;
import org.acivllas.morskoyboy.data.OilFields;
import org.acivllas.morskoyboy.data.RigSystem;
import org.acivllas.morskoyboy.menu.RigMenu;

public final class RepairStationBlock extends OilStationBlock {
    public static final BooleanProperty BROKEN = BooleanProperty.create("broken");
    public final RigSystem system;

    public RepairStationBlock(Properties properties, RigSystem system) {
        super(properties);
        this.system = system;
        registerDefaultState(defaultBlockState().setValue(BROKEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BROKEN);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!next.is(this) && level instanceof ServerLevel server) OilFields.get(server).removeStation(pos);
        super.onRemove(state, level, pos, next, moving);
    }

    private OilFields.Field field(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof OilStationEntity station
                ? OilFields.get(level).findById(station.rigId()) : null;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        var field = field(level, pos);
        boolean broken = field != null && field.broken(system);
        if (state.getValue(BROKEN) != broken) level.setBlockAndUpdate(pos, state.setValue(BROKEN, broken));
        level.scheduleTick(pos, this, 20);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
            var field = field(server, pos);
            if (field == null || !field.central)
                player.displayClientMessage(Component.literal("Укажите ID центральной вышки в настройках"), true);
            else if (!field.broken(system))
                player.displayClientMessage(Component.literal(system.title + " · В норме"), true);
            else RigMenu.open(sp, pos, field, system.ordinal());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
