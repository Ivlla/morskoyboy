package org.acivllas.morskoyboy.voicechat;

import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.packets.StaticSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.data.TeamRolesData;

import java.util.*;

@ForgeVoicechatPlugin
public class MorskoyBoyVoicechatPlugin implements VoicechatPlugin {
    private static final Map<UUID, Long> LAST_PACKET_TIME = new HashMap<>();
    private static final Set<UUID> CURRENTLY_TALKING = new HashSet<>();
    private static MinecraftServer serverInstance;

    private final RadioAudioFilter radioFilter = new RadioAudioFilter();

    public MorskoyBoyVoicechatPlugin() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public String getPluginId() {
        return MorskoyBoy.MODID;
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophonePacket);
        registration.registerEvent(ClientReceiveSoundEvent.StaticSound.class, this::onStaticSound);
        registration.registerEvent(ClientReceiveSoundEvent.EntitySound.class, this::onEntitySound);
    }

    private void onStaticSound(ClientReceiveSoundEvent.StaticSound event) {
        short[] rawAudio = event.getRawAudio();
        short[] filteredAudio = radioFilter.filter(rawAudio);
        event.setRawAudio(filteredAudio);
    }

    private void onEntitySound(ClientReceiveSoundEvent.EntitySound event) {
        UUID playerId = event.getId();
        if (playerId != null && ClientHelper.isSpeakerUsingRadio(playerId)) {
            short[] silence = new short[event.getRawAudio().length];
            event.setRawAudio(silence);
        }
    }

    private void onMicrophonePacket(MicrophonePacketEvent event) {
        VoicechatServerApi api = event.getVoicechat();
        VoicechatConnection senderConnection = event.getSenderConnection();
        if (senderConnection == null) return;

        if (!(senderConnection.getPlayer().getPlayer() instanceof ServerPlayer sender)) return;

        boolean usingRadio = sender.isUsingItem() && sender.getUseItem().is(MorskoyBoy.WALKIE_TALKIE.get());
        if (!usingRadio) return;

        PlayerTeam team = sender.getScoreboard().getPlayersTeam(sender.getScoreboardName());
        if (team == null) return;

        String teamName = team.getName().toLowerCase();
        TeamRolesData rolesData = TeamRolesData.get(sender.level());
        UUID senderUuid = sender.getUUID();
        boolean isCaptain = senderUuid.toString().equals(rolesData.getCaptain(teamName));
        String senderRole = rolesData.getPlayerRole(senderUuid.toString()).toLowerCase(Locale.ROOT);
        String selectedChannel = sender.getPersistentData().getString("morskoyboy_radio_channel");
        if (selectedChannel.isBlank()) selectedChannel = "team";

        serverInstance = sender.server;
        long now = System.currentTimeMillis();

        for (ServerPlayer receiver : sender.server.getPlayerList().getPlayers()) {
            if (receiver == sender) continue;
            PlayerTeam rTeam = receiver.getScoreboard().getPlayersTeam(receiver.getScoreboardName());
            if (rTeam == null || !rTeam.getName().equalsIgnoreCase(teamName)) continue;

            if (!canCommunicate(sender, receiver, rolesData, teamName)) continue;
            if (hasRadioInInventory(receiver)) {
                VoicechatConnection receiverConnection = api.getConnectionOf(receiver.getUUID());
                if (receiverConnection != null) {
                    StaticSoundPacket staticPacket = event.getPacket().toStaticSoundPacket();
                    api.sendStaticSoundPacketTo(receiverConnection, staticPacket);
                }
            }
        }

        synchronized (CURRENTLY_TALKING) {
            if (!CURRENTLY_TALKING.contains(senderUuid)) {
                CURRENTLY_TALKING.add(senderUuid);
            }
            LAST_PACKET_TIME.put(senderUuid, now);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && serverInstance != null) {
            long now = System.currentTimeMillis();
            synchronized (CURRENTLY_TALKING) {
                Iterator<UUID> iterator = CURRENTLY_TALKING.iterator();
                while (iterator.hasNext()) {
                    UUID uuid = iterator.next();
                    Long lastTime = LAST_PACKET_TIME.get(uuid);
                    if (lastTime != null && (now - lastTime) > 400) {
                        iterator.remove();
                    }
                }
            }
        }
    }

    /**
     * Радиосеть внутри одной команды:
     * - капитан связан только с командирами;
     * - командиры связаны с капитаном, всеми командирами и бойцами своей роли;
     * - обычные бойцы связаны со своим командиром и бойцами своей роли.
     */
    private static boolean canCommunicate(ServerPlayer sender, ServerPlayer receiver,
                                          TeamRolesData rolesData, String teamName) {
        String senderId = sender.getUUID().toString();
        String receiverId = receiver.getUUID().toString();
        boolean senderCaptain = senderId.equals(rolesData.getCaptain(teamName));
        boolean receiverCaptain = receiverId.equals(rolesData.getCaptain(teamName));

        String senderRole = rolesData.getPlayerRole(senderId).toLowerCase(Locale.ROOT);
        String receiverRole = rolesData.getPlayerRole(receiverId).toLowerCase(Locale.ROOT);

        boolean senderCommander = isAnyCommander(rolesData, teamName, senderId);
        boolean receiverCommander = isAnyCommander(rolesData, teamName, receiverId);

        if (senderCaptain) return receiverCommander;
        if (receiverCaptain) return senderCommander;

        if (senderCommander && receiverCommander) return true;
        if (senderCommander) return senderRole.equals(receiverRole);
        if (receiverCommander) return senderRole.equals(receiverRole);

        return senderRole.equals(receiverRole);
    }

    private static boolean isAnyCommander(TeamRolesData rolesData, String teamName, String playerId) {
        return rolesData.isCommander(teamName, "pilot", playerId)
                || rolesData.isCommander(teamName, "sailor", playerId)
                || rolesData.isCommander(teamName, "paratrooper", playerId);
    }

    private static boolean hasRadioInInventory(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(MorskoyBoy.WALKIE_TALKIE.get())) {
                return true;
            }
        }
        return false;
    }

    private static class ClientHelper {
        public static boolean isSpeakerUsingRadio(UUID playerId) {
            net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
            if (level != null) {
                net.minecraft.world.entity.player.Player speaker = level.getPlayerByUUID(playerId);
                if (speaker != null) {
                    return speaker.isUsingItem() && speaker.getUseItem().is(MorskoyBoy.WALKIE_TALKIE.get());
                }
            }
            return false;
        }
    }

    public static class RadioAudioFilter {
        private double hp_y1 = 0, hp_x1 = 0;
        private double lp_y1 = 0;

        public short[] filter(short[] rawAudio) {
            short[] filtered = new short[rawAudio.length];
            for (int i = 0; i < rawAudio.length; i++) {
                double input = rawAudio[i];
                double hp_out = 0.85 * (hp_y1 + input - hp_x1);
                hp_x1 = input;
                hp_y1 = hp_out;

                double lp_out = lp_y1 + 0.05 * (hp_out - lp_y1);
                lp_y1 = lp_out;

                double val = lp_out * 6.5;
                if (val > 10000) val = 10000;
                else if (val < -10000) val = -10000;

                filtered[i] = (short) val;
            }
            return filtered;
        }
    }
}