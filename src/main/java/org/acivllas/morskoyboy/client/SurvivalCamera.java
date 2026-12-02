package org.acivllas.morskoyboy.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.acivllas.morskoyboy.MorskoyBoy;

@Mod.EventBusSubscriber(modid = MorskoyBoy.MODID, value = Dist.CLIENT)
public class SurvivalCamera {
    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null || mc.gameMode.getPlayerMode() != GameType.SURVIVAL) return;
        while (mc.options.keyTogglePerspective.consumeClick()) {
            // Discard all queued perspective changes, including remapped keys.
        }
        if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        }
    }
}
