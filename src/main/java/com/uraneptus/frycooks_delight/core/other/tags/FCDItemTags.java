package com.uraneptus.frycooks_delight.core.other.tags;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import vectorwing.farmersdelight.FarmersDelight;

public class FCDItemTags {
    /** Conventional 1.21 tags (formerly {@code forge:seeds/canola} and {@code forge:crops/canola}). */
    public static final TagKey<Item> CANOLA_SEEDS = commonTag("seeds/canola");
    public static final TagKey<Item> CANOLA_CROPS = commonTag("crops/canola");

    /** Anything that counts as frying oil. Adding an entry lets other mods fill the frying cauldron. */
    public static final TagKey<Item> OILS = modTag("oils");

    public static final TagKey<Item> OIL_DESTROYS = modTag("oil_destroys");
    public static final TagKey<Item> BURNS_TO_MORSEL = modTag("burns_to_morsel");
    public static final TagKey<Item> CAUSE_OIL_OVERFLOW = modTag("cause_oil_overflow");
    public static final TagKey<Item> IS_FRIED = modTag("is_fried");
    public static final TagKey<Item> HAS_FISH_SLICE = modTag("has_fish_slice");

    /** Raw fish that is cut into slices by Farmer's Delight. */
    public static final TagKey<Item> FISH_SLICES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(FarmersDelight.MODID, "fish_slices"));

    private static TagKey<Item> modTag(String path) {
        return TagKey.create(Registries.ITEM, FrycooksDelight.modPrefix(path));
    }

    private static TagKey<Item> commonTag(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }
}
