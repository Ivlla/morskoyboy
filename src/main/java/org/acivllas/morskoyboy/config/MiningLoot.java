package org.acivllas.morskoyboy.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.acivllas.morskoyboy.MorskoyBoy;

public final class MiningLoot extends LootModifier {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MorskoyBoy.MODID);
    private static final Codec<MiningLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, MiningLoot::new));
    static { TYPES.register("mining_allowlist", () -> CODEC); }

    private MiningLoot(LootItemCondition[] conditions) { super(conditions); }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        var state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state != null && context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Player
                && !BlockDrops.allows(state)) loot.clear();
        return loot;
    }
}
