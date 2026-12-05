package com.uraneptus.frycooks_delight.data;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ModelProvider;
import vectorwing.farmersdelight.FarmersDelight;

/**
 * Shared helpers for the data generators: registry names plus the resource locations of the
 * block/item models and textures the providers point at.
 */
public final class FCDDatagenUtil {
    public static final String LAYER0 = "layer0";
    public static final ResourceLocation GENERATED = vanillaItemLocation("generated");
    public static final ResourceLocation HANDHELD = vanillaItemLocation("handheld");

    private FCDDatagenUtil() {}

    public static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    public static String name(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getPath();
    }

    public static ResourceLocation modBlockLocation(String path) {
        return FrycooksDelight.modPrefix(ModelProvider.BLOCK_FOLDER + "/" + path);
    }

    public static ResourceLocation modItemLocation(String path) {
        return FrycooksDelight.modPrefix(ModelProvider.ITEM_FOLDER + "/" + path);
    }

    public static ResourceLocation vanillaBlockLocation(String path) {
        return ResourceLocation.withDefaultNamespace(ModelProvider.BLOCK_FOLDER + "/" + path);
    }

    public static ResourceLocation vanillaItemLocation(String path) {
        return ResourceLocation.withDefaultNamespace(ModelProvider.ITEM_FOLDER + "/" + path);
    }

    public static ResourceLocation fdBlockLocation(String path) {
        return ResourceLocation.fromNamespaceAndPath(FarmersDelight.MODID, ModelProvider.BLOCK_FOLDER + "/" + path);
    }

    // Recipe ids of the recipe generators, kept here so every provider agrees on the folder layout.
    public static ResourceLocation craftingPath(String name) {
        return FrycooksDelight.modPrefix("crafting/" + name);
    }

    public static ResourceLocation smeltingPath(String name) {
        return FrycooksDelight.modPrefix("smelting/" + name);
    }

    public static ResourceLocation blastingPath(String name) {
        return FrycooksDelight.modPrefix("blasting/" + name);
    }

    public static ResourceLocation smokingPath(String name) {
        return FrycooksDelight.modPrefix("smoking/" + name);
    }

    public static ResourceLocation campfireCookingPath(String name) {
        return FrycooksDelight.modPrefix("campfire_cooking/" + name);
    }

    public static ResourceLocation stonecuttingPath(String name) {
        return FrycooksDelight.modPrefix("stonecutting/" + name);
    }

    public static ResourceLocation smithingPath(String name) {
        return FrycooksDelight.modPrefix("smithing/" + name);
    }
}
