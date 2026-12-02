package org.acivllas.morskoyboy.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.List;

public final class BlockDrops {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> ALLOWED;
    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ALLOWED = builder.comment("Block IDs that yield their normal loot when mined by a player. An empty list disables all mining drops.")
                .defineListAllowEmpty("allowedBlocks", List.of("minecraft:coal_ore", "minecraft:iron_ore",
                        "minecraft:copper_ore", "minecraft:gold_ore", "minecraft:redstone_ore", "minecraft:lapis_ore",
                        "minecraft:diamond_ore", "minecraft:emerald_ore", "minecraft:deepslate_coal_ore",
                        "minecraft:deepslate_iron_ore", "minecraft:deepslate_copper_ore", "minecraft:deepslate_gold_ore",
                        "minecraft:deepslate_redstone_ore", "minecraft:deepslate_lapis_ore", "minecraft:deepslate_diamond_ore",
                        "minecraft:deepslate_emerald_ore", "minecraft:nether_quartz_ore", "minecraft:nether_gold_ore",
                        "minecraft:ancient_debris", "morskoyboy:oil_barrel"),
                        v -> v instanceof String id && ResourceLocation.tryParse(id) != null);
        SPEC = builder.build();
    }
    public static boolean allows(BlockState state) {
        return ALLOWED.get().contains(ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString());
    }
}
