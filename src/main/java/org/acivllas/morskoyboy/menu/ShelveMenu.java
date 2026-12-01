package org.acivllas.morskoyboy.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.PacketDistributor;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.data.TeamKitsData;
import org.acivllas.morskoyboy.network.ClientboundSyncKitsDataPacket;

public class ShelveMenu extends AbstractContainerMenu {
    private final BlockPos pos;

    public ShelveMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, BlockPos.ZERO);
    }

    public ShelveMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        super(MorskoyBoy.SHELVE_MENU.get(), containerId);
        this.pos = pos;

        if (playerInventory.player instanceof ServerPlayer serverPlayer) {
            PlayerTeam team = serverPlayer.getScoreboard().getPlayersTeam(serverPlayer.getScoreboardName());
            if (team != null) {
                String teamName = team.getName().toLowerCase();
                TeamKitsData data = TeamKitsData.get(serverPlayer.level());

                // При открытии синхронизируем данные о наборах команды
                long gameTime = serverPlayer.level().getGameTime();
                for (ModConfigManager.KitDefinition kit : ModConfigManager.kitDefinitions) {
                    int count = data.getKitCount(teamName, kit.id);
                    long cd = data.getCooldownRemaining(serverPlayer.getUUID(), kit.id, gameTime);
                    MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                            new ClientboundSyncKitsDataPacket(count, cd, kit.id));
                }
            }
        }
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(player.level(), pos), player, MorskoyBoy.SHELVE_BLOCK.get());
    }
}