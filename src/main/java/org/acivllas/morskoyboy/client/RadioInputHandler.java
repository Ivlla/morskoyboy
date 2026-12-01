package org.acivllas.morskoyboy.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MorskoyBoy.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class RadioInputHandler {
    private RadioInputHandler() {}

    @SubscribeEvent
    public static void onRadioLeftClick(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT || event.getAction() != GLFW.GLFW_PRESS) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) return;
        boolean holdingRadio = minecraft.player.getMainHandItem().is(MorskoyBoy.WALKIE_TALKIE.get())
                || minecraft.player.getOffhandItem().is(MorskoyBoy.WALKIE_TALKIE.get());
        if (holdingRadio) {
            event.setCanceled(true);
            MorskoyBoy.CHANNEL.sendToServer(new org.acivllas.morskoyboy.network.ServerboundSelectRadioChannelPacket(""));
        }
    }
}