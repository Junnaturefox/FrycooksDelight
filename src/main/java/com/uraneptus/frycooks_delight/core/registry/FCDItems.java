package com.uraneptus.frycooks_delight.core.registry;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.core.other.FCDProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public class FCDItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FrycooksDelight.MOD_ID);

    public static final DeferredItem<Item> CANOLA = ITEMS.registerSimpleItem("canola");
    public static final DeferredItem<ItemNameBlockItem> CANOLA_SEEDS = ITEMS.registerItem("canola_seeds", properties -> new ItemNameBlockItem(FCDBlocks.CANOLA_PLANT.get(), properties));
    public static final DeferredItem<Item> CANOLA_OIL = ITEMS.registerSimpleItem("canola_oil");
    public static final DeferredItem<BucketItem> HOT_GREASE_BUCKET = ITEMS.registerItem("hot_grease_bucket", properties -> new BucketItem(FCDFluids.HOT_GREASE_SOURCE.get(), properties), FCDProperties.HOT_GREASE_BUCKET);

    public static final DeferredItem<Item> FRIED_POTATO = ITEMS.registerItem("fried_potato", Item::new, FCDProperties.FRIED_POTATO);
    public static final DeferredItem<Item> PLAIN_DONUT = ITEMS.registerItem("plain_donut", Item::new, FCDProperties.PLAIN_DONUT);
    public static final DeferredItem<Item> FRIED_ONION_RING = ITEMS.registerItem("fried_onion_ring", Item::new, FCDProperties.FRIED_ONION_RING);
    public static final DeferredItem<Item> FRIED_CHICKEN_LEG = ITEMS.registerItem("fried_chicken_leg", Item::new, FCDProperties.FRIED_CHICKEN_LEG);
    public static final DeferredItem<Item> FRIED_FISH_SLICE = ITEMS.registerItem("fried_fish_slice", Item::new, FCDProperties.FRIED_FISH_SLICE);
    public static final DeferredItem<Item> BURNT_MORSEL = ITEMS.registerItem("burnt_morsel", Item::new, FCDProperties.BURNT_MORSEL);
    public static final DeferredItem<Item> LARD = ITEMS.registerSimpleItem("lard");

    public static final DeferredItem<BlockItem> CANOLA_CRATE = ITEMS.registerSimpleBlockItem(FCDBlocks.CANOLA_CRATE);
    public static final DeferredItem<BlockItem> WILD_CANOLA = ITEMS.registerSimpleBlockItem(FCDBlocks.WILD_CANOLA);
    public static final DeferredItem<BlockItem> CANOLA_OIL_CAULDRON = ITEMS.registerSimpleBlockItem(FCDBlocks.CANOLA_OIL_CAULDRON);
    public static final DeferredItem<BlockItem> LARD_BLOCK = ITEMS.registerSimpleBlockItem(FCDBlocks.LARD_BLOCK);

    /**
     * Everything that shows up in the creative tab, in display order. The frying cauldron is intentionally
     * left out: it is a world block, not an item the player is supposed to place in that state.
     */
    public static List<Supplier<? extends Item>> creativeTabItems() {
        return List.of(
                CANOLA,
                CANOLA_SEEDS,
                CANOLA_OIL,
                LARD,
                LARD_BLOCK,
                CANOLA_CRATE,
                WILD_CANOLA,
                HOT_GREASE_BUCKET,
                FRIED_POTATO,
                PLAIN_DONUT,
                FRIED_ONION_RING,
                FRIED_CHICKEN_LEG,
                FRIED_FISH_SLICE,
                BURNT_MORSEL);
    }
}
