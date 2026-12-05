package com.uraneptus.frycooks_delight.data.client;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Item models for everything that is not a block item - block items get their model from
 * {@link FCDBlockStateProvider}, which points them at the block model.
 */
public class FCDItemModelProvider extends ItemModelProvider {

    public FCDItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FrycooksDelight.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(FCDItems.CANOLA.get());
        basicItem(FCDItems.CANOLA_SEEDS.get());
        basicItem(FCDItems.CANOLA_OIL.get());
        basicItem(FCDItems.HOT_GREASE_BUCKET.get());
        basicItem(FCDItems.LARD.get());
        basicItem(FCDItems.FRIED_POTATO.get());
        basicItem(FCDItems.PLAIN_DONUT.get());
        basicItem(FCDItems.FRIED_ONION_RING.get());
        basicItem(FCDItems.FRIED_CHICKEN_LEG.get());
        basicItem(FCDItems.FRIED_FISH_SLICE.get());
        basicItem(FCDItems.BURNT_MORSEL.get());
    }
}
