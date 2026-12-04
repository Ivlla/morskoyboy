package org.acivllas.morskoyboy.block.entity;

import org.acivllas.morskoyboy.config.ConfigItems;
import org.joml.Vector3f;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.acivllas.morskoyboy.MorskoyBoy;
import org.acivllas.morskoyboy.config.WorldEventConfig;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SupplyDropBlockEntity extends BlockEntity {
    private static final Map<ServerLevel, Set<BlockPos>> POINTS = new ConcurrentHashMap<>();
    private static final Map<ServerLevel, Map<BlockPos, Long>> ACTIVE_DROPS = new ConcurrentHashMap<>();
    private static final Map<ServerLevel, Map<BlockPos, Long>> SMOKE = new ConcurrentHashMap<>();

    private static final Map<ServerLevel, Long> LAST_DROP = new WeakHashMap<>();

    public SupplyDropBlockEntity(BlockPos pos, BlockState state) {
        super(MorskoyBoy.SUPPLY_DROP_ENTITY.get(), pos, state);
    }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel)
            POINTS.computeIfAbsent(serverLevel, ignored -> ConcurrentHashMap.newKeySet()).add(worldPosition.immutable());
    }

    @Override public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) {
            Set<BlockPos> points = POINTS.get(serverLevel);
            if (points != null) points.remove(worldPosition);
        }
        super.setRemoved();
    }

    private static void trySpawnDrop(ServerLevel serverLevel, long now) {
        long interval = (long) WorldEventConfig.settings.supplyDropIntervalMinutes * 60L * 20L;
        if (interval > 0 && now >= LAST_DROP.getOrDefault(serverLevel, 0L) + interval) {
            List<BlockPos> positions = new ArrayList<>(POINTS.getOrDefault(serverLevel, Collections.emptySet()));
            positions.removeIf(point -> !serverLevel.hasChunkAt(point) || serverLevel.isOutsideBuildHeight(point.above(2))
                    || !serverLevel.getBlockState(point).is(MorskoyBoy.SUPPLY_DROP.get())
                    || !serverLevel.getBlockState(point.above(2)).canBeReplaced());
            positions.sort(Comparator.comparingLong(BlockPos::asLong));
            if (!positions.isEmpty()) {
                int selected = new Random(serverLevel.getSeed() ^ (now / interval)).nextInt(positions.size());
                if (spawnDrop(serverLevel, positions.get(selected), now)) LAST_DROP.put(serverLevel, now);
            }
        }
    }

    private static boolean spawnDrop(ServerLevel level, BlockPos point, long now) {
        BlockPos chestPos = point.above(2);
        if (!level.getBlockState(chestPos).canBeReplaced()) return false;
        if (!level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState())) return false;
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            for (int i = 0; i < WorldEventConfig.settings.supplyLoot.size() && i < chest.getContainerSize(); i++) {
                WorldEventConfig.LootEntry entry = WorldEventConfig.settings.supplyLoot.get(i);
                ResourceLocation id = ResourceLocation.tryParse(entry.item == null ? "" : entry.item);
                if (id == null) continue;
                var item = ForgeRegistries.ITEMS.getValue(id);
                if (item != null && item != net.minecraft.world.item.Items.AIR && entry.count > 0) {
                    ItemStack stack = new ItemStack(item, entry.count);
                    ConfigItems.applyTag(stack, entry.nbt);
                    stack.setCount(Math.min(stack.getCount(), stack.getMaxStackSize()));
                    chest.setItem(i, stack);
                }
            }
            chest.setChanged();
        }
        long smokeEnd = now + (long) WorldEventConfig.settings.supplySmokeSeconds * 20L;
        long removeAt = now + (long) WorldEventConfig.settings.supplyChestLifetimeMinutes * 60L * 20L;
        SMOKE.computeIfAbsent(level, ignored -> new ConcurrentHashMap<>()).put(chestPos, smokeEnd);
        ACTIVE_DROPS.computeIfAbsent(level, ignored -> new ConcurrentHashMap<>()).put(chestPos, removeAt);
        level.players().forEach(player -> player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c§l[СНАБЖЕНИЕ] §fНа карте появился груз! Ищите красный дым.")));
        return true;
    }

    public static void tickWorld(ServerLevel level) {
        long now = level.getGameTime();
        trySpawnDrop(level, now);
        Map<BlockPos, Long> smoke = SMOKE.get(level);
        if (smoke != null) {
            Iterator<Map.Entry<BlockPos, Long>> iterator = smoke.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                if (now >= entry.getValue()) { iterator.remove(); continue; }
                BlockPos pos = entry.getKey();
                level.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.02F, 0.02F), 1.8F),
                        pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5,
                        8, 0.25, 0.45, 0.25, 0.01);
            }
        }
        Map<BlockPos, Long> drops = ACTIVE_DROPS.get(level);
        if (drops != null) {
            Iterator<Map.Entry<BlockPos, Long>> iterator = drops.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                if (now >= entry.getValue()) {
                    if (level.getBlockState(entry.getKey()).is(Blocks.CHEST)) level.removeBlock(entry.getKey(), false);
                    iterator.remove();
                }
            }
        }
    }
}