package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.registries.ForgeRegistries;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.entity.OreReceiverBlockEntity;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.jetbrains.annotations.Nullable;

public class OreReceiverBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE_NORTH = Shapes.box(0.4375, 0.0, 0.375, 2.4375, 1.0, 1.4375);
    private static final VoxelShape SHAPE_SOUTH = Shapes.box(-1.4375, 0.0, -0.4375, 0.5625, 1.0, 0.625);
    private static final VoxelShape SHAPE_EAST = Shapes.box(-0.4375, 0.0, 0.4375, 0.625, 1.0, 2.4375);
    private static final VoxelShape SHAPE_WEST = Shapes.box(0.375, 0.0, -1.4375, 1.4375, 1.0, 0.5625);

    public OreReceiverBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        switch (facing) {
            case SOUTH:
                return SHAPE_SOUTH;
            case EAST:
                return SHAPE_EAST;
            case WEST:
                return SHAPE_WEST;
            case NORTH:
            default:
                return SHAPE_NORTH;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.getShape(state, level, pos, context);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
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
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof OreReceiverBlockEntity receiver) {
                PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                if (team != null) {
                    receiver.setAttachedTeam(team.getName().toLowerCase());
                }
            }
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.isEmpty()) return InteractionResult.PASS;

        ResourceLocation itemRegName = ForgeRegistries.ITEMS.getKey(heldItem.getItem());
        if (itemRegName == null) return InteractionResult.PASS;

        String regNameStr = itemRegName.toString();
        ModConfigManager.OrePrice matchedPrice = ModConfigManager.orePrices.stream()
                .filter(o -> o.id.equalsIgnoreCase(regNameStr))
                .findFirst()
                .orElse(null);

        if (matchedPrice != null) {
            PlayerTeam playerTeamObj = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            String playerTeamName = playerTeamObj != null ? playerTeamObj.getName().toLowerCase() : "";

            if (!level.isClientSide) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof OreReceiverBlockEntity receiver) {
                    // Привязываем приёмник к команде игрока, если приёмник пуст
                    if (receiver.getAttachedTeam().isEmpty() && !playerTeamName.isEmpty()) {
                        receiver.setAttachedTeam(playerTeamName);
                    }

                    int count = heldItem.getCount();
                    int totalValue = matchedPrice.price * count;

                    if (receiver.startProcessing(totalValue)) {
                        if (!player.isCreative()) {
                            heldItem.shrink(count);
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
            } else {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OreReceiverBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, MorskoyBoy.ORE_RECEIVER_ENTITY.get(), OreReceiverBlockEntity::tick);
    }
}