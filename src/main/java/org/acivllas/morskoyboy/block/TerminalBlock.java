package org.acivllas.morskoyboy.block;

import org.acivllas.morskoyboy.block.entity.TerminalBlockEntity;
import org.acivllas.morskoyboy.data.TeamRolesData;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

public class TerminalBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public TerminalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof TerminalBlockEntity terminal) {
            PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (team != null) terminal.setTeamName(team.getName());
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TerminalBlockEntity terminal) {
                PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                if (team == null) {
                    player.displayClientMessage(Component.literal("§cВы не состоите в команде!"), true);
                    return InteractionResult.FAIL;
                }

                String teamName = team.getName().toLowerCase();
                TeamRolesData rolesData = TeamRolesData.get(level);
                String playerUuid = player.getUUID().toString();

                boolean isCaptain = playerUuid.equals(rolesData.getCaptain(teamName));
                String role = rolesData.getPlayerRole(playerUuid);
                boolean isCommander = rolesData.isCommander(teamName, role, playerUuid);

                if (!isCaptain && !isCommander) {
                    player.displayClientMessage(Component.literal("§cТолько капитан или командир отряда может использовать терминал"), true);
                    return InteractionResult.FAIL;
                }

                NetworkHooks.openScreen((ServerPlayer) player, terminal, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TerminalBlockEntity(pos, state);
    }
}