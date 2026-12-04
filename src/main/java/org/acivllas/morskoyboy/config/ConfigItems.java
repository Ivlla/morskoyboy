package org.acivllas.morskoyboy.config;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.acivllas.morskoyboy.config.ModConfigManager.KitItem;

import java.util.ArrayList;
import java.util.List;

public final class ConfigItems {
    private static final Gson GSON = new Gson();
    private ConfigItems() {}

    public static KitItem fromStack(ItemStack stack) {
        return new KitItem(ForgeRegistries.ITEMS.getKey(stack.getItem()).toString(),
                stack.getCount(), stack.getTag() == null ? "" : stack.getTag().toString());
    }

    public static CompoundTag parseTag(String nbt) {
        if (nbt == null || nbt.isBlank()) return null;
        try {
            return TagParser.parseTag(nbt);
        } catch (CommandSyntaxException ex) {
            throw new IllegalArgumentException("Некорректный NBT: " + ex.getMessage(), ex);
        }
    }

    public static void applyTag(ItemStack stack, String nbt) {
        CompoundTag tag = parseTag(nbt);
        if (tag != null) stack.setTag(tag);
    }

    public static String encode(List<? extends KitItem> items) {
        return GSON.toJson(items == null ? List.of() : items);
    }

    public static List<KitItem> decode(String json) {
        if (json == null || json.isBlank()) return List.of();
        return GSON.fromJson(json, new TypeToken<List<KitItem>>() {}.getType());
    }

    public static String armorTag(List<String> tags, int slot) {
        return tags != null && slot < tags.size() ? tags.get(slot) : "";
    }

    public static String encodeArmor(List<String> ids, List<String> tags) {
        List<KitItem> items = new ArrayList<>();
        if (ids != null) {
            for (int i = 0; i < ids.size(); i++)
                items.add(new KitItem(ids.get(i), 1, armorTag(tags, i)));
        }
        return encode(items);
    }
}
