package org.acivllas.morskoyboy.menu;

import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.TeamBalancesData;
import org.acivllas.morskoyboy.data.TeamRolesData;
import org.acivllas.morskoyboy.network.ClientboundTeamBalancePacket;
import org.acivllas.morskoyboy.network.ServerboundPromoteCommanderPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.PacketDistributor;

public class TerminalMenu extends AbstractContainerMenu {
    private final BlockPos pos;

    public TerminalMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, BlockPos.ZERO);
    }

    public TerminalMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        super(MorskoyBoy.TERMINAL_MENU.get(), containerId);
        this.pos = pos;

        if (playerInventory.player instanceof ServerPlayer serverPlayer) {
            PlayerTeam team = serverPlayer.getScoreboard().getPlayersTeam(serverPlayer.getScoreboardName());
            if (team != null) {
                String teamName = team.getName().toLowerCase();

                // 1. Отправляем баланс команды
                int balance = TeamBalancesData.get(serverPlayer.level()).getBalance(teamName);
                MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new ClientboundTeamBalancePacket(balance));

                // 2. Сразу отправляем список экипажа (Капитан, Командиры и Матросы)
                TeamRolesData rolesData = TeamRolesData.get(serverPlayer.level());
                ServerboundPromoteCommanderPacket.syncCrewListToTeam(serverPlayer, teamName, rolesData);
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
        return stillValid(ContainerLevelAccess.create(player.level(), pos), player, MorskoyBoy.TERMINAL_BLOCK.get());
    }
}