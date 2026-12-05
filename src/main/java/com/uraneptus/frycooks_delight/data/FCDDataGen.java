package com.uraneptus.frycooks_delight.data;

import com.uraneptus.frycooks_delight.data.client.FCDBlockStateProvider;
import com.uraneptus.frycooks_delight.data.client.FCDItemModelProvider;
import com.uraneptus.frycooks_delight.data.client.FCDLangProvider;
import com.uraneptus.frycooks_delight.data.client.FCDSoundDefinitionsProvider;
import com.uraneptus.frycooks_delight.data.server.FCDDataMapProvider;
import com.uraneptus.frycooks_delight.data.server.FCDDatapackBuiltinEntriesProvider;
import com.uraneptus.frycooks_delight.data.server.advancements.FCDAdvancementProvider;
import com.uraneptus.frycooks_delight.data.server.loot.FCDLootTableProvider;
import com.uraneptus.frycooks_delight.data.server.recipe.FCDRecipeProvider;
import com.uraneptus.frycooks_delight.data.server.tags.FCDBiomeTagsProvider;
import com.uraneptus.frycooks_delight.data.server.tags.FCDBlockTagsProvider;
import com.uraneptus.frycooks_delight.data.server.tags.FCDEntityTypeTagsProvider;
import com.uraneptus.frycooks_delight.data.server.tags.FCDFluidTagsProvider;
import com.uraneptus.frycooks_delight.data.server.tags.FCDItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

public final class FCDDataGen {
    private FCDDataGen() {}

    public static void gather(GatherDataEvent event) {
        PackOutput output = event.getGenerator().getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        // assets/ and sounds.json
        if (event.includeClient()) {
            event.addProvider(new FCDBlockStateProvider(output, existingFileHelper));
            event.addProvider(new FCDItemModelProvider(output, existingFileHelper));
            event.addProvider(new FCDLangProvider(output));
            event.addProvider(new FCDSoundDefinitionsProvider(output, existingFileHelper));
        }

        // data/ tag files. The item tag provider needs the block tag provider's contents provider,
        // so it has to be created after it.
        if (event.includeServer()) {
            FCDBlockTagsProvider blockTags = event.addProvider(new FCDBlockTagsProvider(output, lookupProvider, existingFileHelper));
            event.addProvider(new FCDItemTagsProvider(output, lookupProvider, blockTags.contentsGetter(), existingFileHelper));
            event.addProvider(new FCDBiomeTagsProvider(output, lookupProvider, existingFileHelper));
            event.addProvider(new FCDFluidTagsProvider(output, lookupProvider, existingFileHelper));
            event.addProvider(new FCDEntityTypeTagsProvider(output, lookupProvider, existingFileHelper));

            // Recipes, loot, advancements and the datapack registries (worldgen, damage type, compostables).
            event.addProvider(new FCDRecipeProvider(output, lookupProvider));
            event.addProvider(new FCDLootTableProvider(output, lookupProvider));
            event.addProvider(new FCDAdvancementProvider(output, lookupProvider, existingFileHelper));
            event.addProvider(new FCDDatapackBuiltinEntriesProvider(output, lookupProvider));
            event.addProvider(new FCDDataMapProvider(output, lookupProvider));
        }
    }
}
