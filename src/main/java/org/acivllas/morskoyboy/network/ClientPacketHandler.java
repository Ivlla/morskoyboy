package org.acivllas.morskoyboy.network;

import org.acivllas.morskoyboy.client.TerminalScreen;
import org.acivllas.morskoyboy.client.ShelveScreen;
import org.acivllas.morskoyboy.client.FlagsHudOverlay;
import org.acivllas.morskoyboy.client.RoleSelectionScreen;
import org.acivllas.morskoyboy.config.ModConfigManager;
import net.minecraft.client.Minecraft;

public class ClientPacketHandler {
    public static void openRadioChannels(ClientboundRadioChannelsPacket packet) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && client.screen == null) {
            client.setScreen(new org.acivllas.morskoyboy.client.RadioChannelScreen(packet.channels()));
        }
    }

    public static void handleCasinoResult(ClientboundCasinoResultPacket msg) {
        TerminalScreen.handleCasinoResult(msg.slot1, msg.slot2, msg.slot3, msg.winAmount);
    }

    public static void handleCrewList(ClientboundCrewListPacket msg) {
        TerminalScreen.cachedCrewList = msg.crew;
    }

    public static void handleDeliveryStatus(ClientboundDeliveryStatusPacket msg) {
        if (msg.type == 0) {
            TerminalScreen.deliveryTicksRemaining = msg.ticksRemaining;
            TerminalScreen.deliveryTotalDuration = msg.totalDuration;
        } else {
            TerminalScreen.kitsDeliveryTicksRemaining = msg.ticksRemaining;
            TerminalScreen.kitsDeliveryTotalDuration = msg.totalDuration;
        }
    }

    public static void handleOpenRoleSelection(ClientboundOpenRoleSelectionPacket msg) {
        Minecraft.getInstance().setScreen(new RoleSelectionScreen(msg.pilotCount, msg.sailorCount));
    }

    public static void handleSyncConfigs(ClientboundSyncConfigsPacket msg) {
        ModConfigManager.marketProducts = msg.market;
        ModConfigManager.kitDefinitions = msg.kits;
    }

    public static void handleSyncFlags(ClientboundSyncFlagsPacket msg) {
        FlagsHudOverlay.redFlagsCount = msg.redFlags;
        FlagsHudOverlay.blueFlagsCount = msg.blueFlags;
        FlagsHudOverlay.isGameStarted = msg.gameStarted;
    }

    public static void handleSyncKitsData(ClientboundSyncKitsDataPacket msg) {
        ShelveScreen.updateCachedKitData(msg.kitId, msg.count, msg.cooldown);
    }

    public static void handleTeamBalance(ClientboundTeamBalancePacket msg) {
        TerminalScreen.cachedBalance = msg.balance;
    }
}