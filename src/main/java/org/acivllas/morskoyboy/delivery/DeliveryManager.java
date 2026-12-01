package org.acivllas.morskoyboy.delivery;

import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.block.entity.DeliveryPadBlockEntity;
import org.acivllas.morskoyboy.data.TeamKitsData;
import org.acivllas.morskoyboy.network.ClientboundDeliveryStatusPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

@Mod.EventBusSubscriber(modid = MorskoyBoy.MODID)
public class DeliveryManager extends SavedData {
    private final List<DeliveryTask> activeDeliveries = new ArrayList<>();

    public static class DeliveryTask {
        public String team;
        public String targetId; // Хранит ID товара из конфига (например, "turret")
        public int ticksRemaining;
        public int totalDuration;
        public int type; // 0 - Техника (Блоки), 1 - Наборы

        public DeliveryTask(String team, String targetId, int ticksRemaining, int totalDuration, int type) {
            this.team = team;
            this.targetId = targetId;
            this.ticksRemaining = ticksRemaining;
            this.totalDuration = totalDuration;
            this.type = type;
        }
    }

    public boolean isDeliveryActive(String team, int type) {
        for (DeliveryTask task : activeDeliveries) {
            if (task.team.equals(team.toLowerCase()) && task.type == type) return true;
        }
        return false;
    }

    public void addDelivery(String team, String targetId, int duration, int type) {
        activeDeliveries.add(new DeliveryTask(team.toLowerCase(), targetId, duration, duration, type));
        this.setDirty();
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel serverLevel) {
            DeliveryManager manager = serverLevel.getDataStorage().computeIfAbsent(DeliveryManager::load, DeliveryManager::new, "deliveries");

            Iterator<DeliveryTask> iterator = manager.activeDeliveries.iterator();
            while (iterator.hasNext()) {
                DeliveryTask task = iterator.next();
                task.ticksRemaining--;
                manager.setDirty();

                syncStatusToTeam(serverLevel, task);

                if (task.ticksRemaining <= 0) {
                    if (task.type == 0) {
                        spawnVehicle(serverLevel, task);
                    } else if (task.type == 1) {
                        TeamKitsData.get(serverLevel).addKits(task.team, task.targetId, 5);
                    }
                    iterator.remove();
                    syncStatusToTeam(serverLevel, new DeliveryTask(task.team, "", 0, 0, task.type));
                }
            }
        }
    }

    private static void syncStatusToTeam(ServerLevel level, DeliveryTask task) {
        ClientboundDeliveryStatusPacket packet = new ClientboundDeliveryStatusPacket(task.ticksRemaining, task.totalDuration, task.type);
        level.players().forEach(player -> {
            PlayerTeam playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
            if (playerTeam != null && playerTeam.getName().toLowerCase().equals(task.team)) {
                MorskoyBoy.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
            }
        });
    }

    // Вспомогательный метод для поиска ближайшего свободного пространства (воздуха)
    private static BlockPos findNearestFreeSpace(ServerLevel level, BlockPos startPos) {
        if (level.getBlockState(startPos).isAir()) {
            return startPos;
        }

        BlockPos nearest = null;
        double nearestDistSq = Double.MAX_VALUE;

        // Сканируем область 7x4x7 вокруг начальной точки
        // Ищем только на уровне площадки и выше нее (dy от 0 до 3)
        for (int dy = 0; dy <= 3; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos candidate = startPos.offset(dx, dy, dz);
                    if (level.getBlockState(candidate).isAir()) {
                        double distSq = startPos.distSqr(candidate);
                        if (distSq < nearestDistSq) {
                            nearestDistSq = distSq;
                            nearest = candidate.immutable();
                        }
                    }
                }
            }
        }
        return nearest;
    }

    private static void spawnVehicle(ServerLevel level, DeliveryTask task) {
        BlockPos padPos = findDeliveryPad(level, task.team);
        if (padPos == null) {
            level.players().forEach(player -> {
                PlayerTeam playerTeam = player.getScoreboard().getPlayersTeam(player.getScoreboardName());
                if (playerTeam != null && playerTeam.getName().toLowerCase().equals(task.team)) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            "§c[Доставка] Ошибка: площадка доставки не найдена или не зарегистрирована! Пожалуйста, переустановите её."
                    ));
                }
            });
            return;
        }

        BlockPos spawnPos = findNearestFreeSpace(level, padPos.above());
        if (spawnPos == null) {
            spawnPos = padPos.above();
        }

        org.acivllas.morskoyboy.config.ModConfigManager.MarketProduct product =
                org.acivllas.morskoyboy.config.ModConfigManager.marketProducts.stream()
                        .filter(p -> p.id.equals(task.targetId)).findFirst().orElse(null);

        if (product == null) return;

        String blockIdStr = product.blockId;
        String nbtStr = product.nbt;

        ResourceLocation blockLoc = new ResourceLocation(blockIdStr);
        Block block = ForgeRegistries.BLOCKS.getValue(blockLoc);
        if (block == null || block == Blocks.AIR) return;

        level.setBlock(spawnPos, block.defaultBlockState(), 3);

        if (nbtStr != null && !nbtStr.trim().isEmpty()) {
            try {
                CompoundTag parsedNbt = TagParser.parseTag(nbtStr);
                BlockEntity blockEntity = level.getBlockEntity(spawnPos);
                if (blockEntity == null) {
                    blockEntity = level.getChunkAt(spawnPos).getBlockEntity(spawnPos, net.minecraft.world.level.chunk.LevelChunk.EntityCreationType.IMMEDIATE);
                }
                if (blockEntity != null) {
                    CompoundTag currentNbt = blockEntity.saveWithoutMetadata();

                    parsedNbt.remove("x");
                    parsedNbt.remove("y");
                    parsedNbt.remove("z");
                    parsedNbt.remove("id");

                    currentNbt.merge(parsedNbt);
                    blockEntity.load(currentNbt);
                    blockEntity.setChanged();
                    level.sendBlockUpdated(spawnPos, block.defaultBlockState(), block.defaultBlockState(), 3);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static BlockPos findDeliveryPad(ServerLevel level, String team) {
        BlockPos pos = org.acivllas.morskoyboy.data.DeliveryPadsData.get(level).findPadForTeam(team);
        if (pos != null) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof DeliveryPadBlockEntity pad && pad.getTeamColor().equalsIgnoreCase(team)) {
                return pos;
            } else {
                org.acivllas.morskoyboy.data.DeliveryPadsData.get(level).removePad(pos);
            }
        }
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (DeliveryTask task : activeDeliveries) {
            CompoundTag t = new CompoundTag();
            t.putString("team", task.team);
            t.putString("targetId", task.targetId);
            t.putInt("ticks", task.ticksRemaining);
            t.putInt("total", task.totalDuration);
            t.putInt("type", task.type);
            list.add(t);
        }
        tag.put("tasks", list);
        return tag;
    }

    public static DeliveryManager load(CompoundTag tag) {
        DeliveryManager manager = new DeliveryManager();
        ListTag list = tag.getList("tasks", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            manager.activeDeliveries.add(new DeliveryTask(
                    t.getString("team"),
                    t.getString("targetId"),
                    t.getInt("ticks"),
                    t.getInt("total"),
                    t.contains("type") ? t.getInt("type") : 0
            ));
        }
        return manager;
    }
}