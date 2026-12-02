package org.acivllas.morskoyboy.network.map;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.OilEruptionBlock;
import org.acivllas.morskoyboy.client.map.OilSettingsScreen;
import org.acivllas.morskoyboy.data.OilFields;

import java.util.function.Supplier;

public record OilSettingsPacket(ResourceLocation dimension, BlockPos pos, boolean save, int radius, double rate) {
    public static void encode(OilSettingsPacket msg, FriendlyByteBuf buf) {
        buf.writeResourceLocation(msg.dimension);
        buf.writeBlockPos(msg.pos);
        buf.writeBoolean(msg.save);
        if (msg.save) {
            buf.writeVarInt(msg.radius);
            buf.writeDouble(msg.rate);
        }
    }

    public static OilSettingsPacket decode(FriendlyByteBuf buf) {
        var dimension = buf.readResourceLocation();
        var pos = buf.readBlockPos();
        boolean save = buf.readBoolean();
        return new OilSettingsPacket(dimension, pos, save, save ? buf.readVarInt() : 0, save ? buf.readDouble() : 0);
    }

    public static void handle(OilSettingsPacket msg, Supplier<NetworkEvent.Context> context) {
        var ctx = context.get();
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (player == null || !player.isCreative()) return;
            var level = player.serverLevel();
            if (!level.dimension().location().equals(msg.dimension) || !player.canReach(msg.pos, 0)
                    || !level.hasChunkAt(msg.pos)) return;
            var state = level.getBlockState(msg.pos);
            if (!(state.getBlock() instanceof OilEruptionBlock)) return;
            var fields = OilFields.get(level);
            var field = fields.register(msg.pos, state.is(MorskoyBoy.CENTRAL_RIG.get()), level.getGameTime());
            if (!msg.save) {
                MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                        new Open(msg.dimension, msg.pos, field.radius, field.barrelsPerMinute));
            } else if (OilFields.validSettings(msg.radius, msg.rate)) {
                fields.configure(field, msg.radius, msg.rate, level.getGameTime());
                player.displayClientMessage(Component.literal("Настройки нефтяной точки сохранены"), true);
            }
        });
        ctx.setPacketHandled(true);
    }

    public record Open(ResourceLocation dimension, BlockPos pos, int radius, double rate) {
        public static void encode(Open msg, FriendlyByteBuf buf) {
            buf.writeResourceLocation(msg.dimension);
            buf.writeBlockPos(msg.pos);
            buf.writeVarInt(msg.radius);
            buf.writeDouble(msg.rate);
        }

        public static Open decode(FriendlyByteBuf buf) {
            return new Open(buf.readResourceLocation(), buf.readBlockPos(), buf.readVarInt(), buf.readDouble());
        }

        public static void handle(Open msg, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> OilSettingsScreen.open(msg)));
            context.get().setPacketHandled(true);
        }
    }
}
