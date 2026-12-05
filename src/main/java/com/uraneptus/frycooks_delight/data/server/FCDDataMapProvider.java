package com.uraneptus.frycooks_delight.data.server;

import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Compostables.
 * <p>
 * 1.20.1 registered these with {@code ComposterBlock.add(chance, item)}; in 1.21.1 that in-code map is
 * replaced by the {@code neoforge:compostables} data map, so the same three entries are emitted as data.
 * Villager composting stays off, which is what {@code ComposterBlock.add} did for modded items.
 */
public class FCDDataMapProvider extends DataMapProvider {

    public FCDDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        Builder<Compostable, Item> compostables = this.builder(NeoForgeDataMaps.COMPOSTABLES);
        compostable(compostables, FCDBlocks.WILD_CANOLA.get().asItem(), 0.65F);
        compostable(compostables, FCDItems.CANOLA_SEEDS.get(), 0.3F);
        compostable(compostables, FCDItems.CANOLA.get(), 0.65F);
    }

    private static void compostable(Builder<Compostable, Item> compostables, Item item, float chance) {
        compostables.add(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)), new Compostable(chance), false);
    }
}
