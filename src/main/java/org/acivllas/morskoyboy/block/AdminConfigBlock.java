package org.acivllas.morskoyboy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.acivllas.morskoyboy.menu.AdminConfigMenu;

public class AdminConfigBlock extends Block {
    public AdminConfigBlock(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer) || !serverPlayer.hasPermissions(2)) {
            player.sendSystemMessage(Component.literal("§cПульт доступен только операторам сервера."));
            return InteractionResult.CONSUME;
        }
        org.acivllas.morskoyboy.MorskoyBoy.CHANNEL.send(
                net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> serverPlayer),
                new org.acivllas.morskoyboy.network.ClientboundSyncAdminDataPacket());
        NetworkHooks.openScreen(serverPlayer, new AdminConfigMenu.Provider(pos), pos);
        return InteractionResult.CONSUME;
    }
}
