package com.uraneptus.frycooks_delight.data.server.tags;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.core.other.tags.FCDBlockTags;
import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class FCDBlockTagsProvider extends BlockTagsProvider {

    public FCDBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, FrycooksDelight.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.CROPS).add(FCDBlocks.CANOLA_PLANT.get());
        tag(BlockTags.SMALL_FLOWERS).add(FCDBlocks.WILD_CANOLA.get(), FCDBlocks.CANOLA_PLANT.get());
        // Anything Farmer's Delight accepts as a heat source also heats the frying cauldron.
        tag(FCDBlockTags.FRY_HEAT_SOURCES).addTag(ModTags.Blocks.HEAT_SOURCES);
    }
}
