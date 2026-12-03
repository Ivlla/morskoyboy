package org.acivllas.morskoyboy.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.network.map.OilMapPacket;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = MorskoyBoy.MODID, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class OilRigSound extends AbstractTickableSoundInstance {
    private static final Map<BlockPos, OilRigSound> playing = new HashMap<>();
    private final ClientLevel level;

    private OilRigSound(ClientLevel level, BlockPos pos) {
        super(MorskoyBoy.OIL_RIG_RUNNING.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.level = level;
        x = pos.getX() + 0.5;
        y = pos.getY() + 0.5;
        z = pos.getZ() + 0.5;
        looping = true;
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onLogout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        playing.values().forEach(sound -> Minecraft.getInstance().getSoundManager().stop(sound));
        playing.clear();
    }

    public static void update(OilMapPacket packet) {
        var client = Minecraft.getInstance();
        if (client.level == null || client.player == null ||
                !client.level.dimension().location().equals(packet.dimension())) return;

        var manager = client.getSoundManager();
        Set<BlockPos> audible = new HashSet<>();
        // Let the 8.4-second siren finish before starting the machinery.
        for (var marker : packet.markers()) {
            if (marker.central() && marker.active() && marker.fuseSecondsLeft() <= 291 &&
                    marker.pos().closerToCenterThan(client.player.position(), 16)) {
                audible.add(marker.pos());
            }
        }
        playing.entrySet().removeIf(entry -> {
            var sound = entry.getValue();
            if (sound.level == client.level && audible.contains(entry.getKey()) && manager.isActive(sound)) return false;
            manager.stop(sound);
            return true;
        });
        for (BlockPos pos : audible) {
            playing.computeIfAbsent(pos, key -> {
                var sound = new OilRigSound(client.level, key);
                manager.play(sound);
                return sound;
            });
        }
    }

    @Override
    public void tick() {
        if (Minecraft.getInstance().level != level) stop();
    }
}
