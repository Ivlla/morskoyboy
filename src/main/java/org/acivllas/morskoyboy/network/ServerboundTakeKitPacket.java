package org.acivllas.morskoyboy.network;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.NetworkEvent;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.ModConfigManager;
import org.acivllas.morskoyboy.data.TeamKitsData;

import java.util.function.Supplier;

public class ServerboundTakeKitPacket {
    private final String kitId;

    public ServerboundTakeKitPacket(String kitId) {
        this.kitId = kitId;
    }

    public static void encode(ServerboundTakeKitPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.kitId);
    }

    public static ServerboundTakeKitPacket decode(FriendlyByteBuf buf) {
        return new ServerboundTakeKitPacket(buf.readUtf());
    }

    public static void handle(ServerboundTakeKitPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            PlayerTeam team = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (team == null) return;

            String teamName = team.getName().toLowerCase();
            TeamKitsData kitsData = TeamKitsData.get(player.level());

            ModConfigManager.KitDefinition kitDef = ModConfigManager.kitDefinitions.stream()
                    .filter(k -> k.id.equals(msg.kitId)).findFirst().orElse(null);

            if (kitDef == null) return;

            String kitTeam = kitDef.team != null ? kitDef.team.toLowerCase() : "all";
            if (!kitTeam.equals("all") && !kitTeam.equals(teamName)) {
                player.sendSystemMessage(Component.literal("§cЭтот набор заблокирован для вашей команды!"));
                return;
            }

            long gameTime = player.level().getGameTime();
            long cdRemaining = kitsData.getCooldownRemaining(player.getUUID(), msg.kitId, gameTime);
            if (cdRemaining > 0) {
                player.sendSystemMessage(Component.literal("§cЭтот набор еще на перезарядке! Осталось: " + (cdRemaining / 20) + " сек."));
                return;
            }

            if (kitsData.getKitCount(teamName, msg.kitId) <= 0) {
                player.sendSystemMessage(Component.literal("§cНа стеллаже нет доступных наборов этого типа!"));
                return;
            }

            if (kitsData.takeKit(teamName, msg.kitId, player.getUUID(), gameTime, kitDef.cooldownSeconds)) {
                for (ModConfigManager.KitItem ki : kitDef.items) {
                    Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(ki.item));
                    if (item != null) {
                        ItemStack stack = new ItemStack(item, ki.count);

                        // Парсим и записываем NBT тег предмета
                        if (ki.nbt != null && !ki.nbt.trim().isEmpty()) {
                            try {
                                CompoundTag parsedNbt = TagParser.parseTag(ki.nbt);
                                stack.setTag(parsedNbt);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        if (!player.getInventory().add(stack)) {
                            player.drop(stack, false);
                        }
                    }
                }
                player.sendSystemMessage(Component.literal("§aВы успешно взяли набор: " + kitDef.name));

                MorskoyBoy.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                        new ClientboundSyncKitsDataPacket(kitsData.getKitCount(teamName, msg.kitId), kitsData.getCooldownRemaining(player.getUUID(), msg.kitId, gameTime), msg.kitId));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}