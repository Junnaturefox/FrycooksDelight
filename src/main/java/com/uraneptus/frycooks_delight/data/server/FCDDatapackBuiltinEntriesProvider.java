package com.uraneptus.frycooks_delight.data.server;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.core.other.tags.FCDBiomeTags;
import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import com.uraneptus.frycooks_delight.core.registry.FCDDamageTypes;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.registry.ModBiomeFeatures;
import vectorwing.farmersdelight.common.world.configuration.WildCropConfiguration;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Datapack registries: the wild canola worldgen entry (configured + placed feature), the biome modifier
 * that actually places it and the frying damage type.
 * <p>
 * The {@code forge:add_features} modifier of 1.20.1 is {@code neoforge:add_features} in 1.21.1, and the
 * registry now lives under {@link NeoForgeRegistries.Keys#BIOME_MODIFIERS}.
 */
public class FCDDatapackBuiltinEntriesProvider extends DatapackBuiltinEntriesProvider {
    private static final RegistrySetBuilder SET_BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ConfiguredFeatures::create)
            .add(Registries.PLACED_FEATURE, PlacedFeatures::create)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, BiomeModifiers::create)
            .add(Registries.DAMAGE_TYPE, DamageSources::create);

    public FCDDatapackBuiltinEntriesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, SET_BUILDER, Set.of(FrycooksDelight.MOD_ID));
    }

    public static final ResourceKey<ConfiguredFeature<?, ?>> CONFIGURED_WILD_CANOLA = ResourceKey.create(Registries.CONFIGURED_FEATURE, FrycooksDelight.modPrefix("wild_canola"));
    public static final ResourceKey<PlacedFeature> PLACED_WILD_CANOLA = ResourceKey.create(Registries.PLACED_FEATURE, FrycooksDelight.modPrefix("wild_canola"));

    private static class ConfiguredFeatures {
        static final Holder<ConfiguredFeature<?, ?>> PRIMARY_CONFIGURED_FEATURE = Holder.direct(new ConfiguredFeature<>(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(FCDBlocks.WILD_CANOLA.get()))));
        static final Holder<PlacedFeature> PRIMARY_PLACED_FEATURE = Holder.direct(new PlacedFeature(PRIMARY_CONFIGURED_FEATURE, List.of(BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.matchesBlocks(Blocks.AIR), BlockPredicate.matchesTag(new Vec3i(0, -1, 0), BlockTags.DIRT))))));

        static final Holder<ConfiguredFeature<?, ?>> SECONDARY_CONFIGURED_FEATURE = Holder.direct(new ConfiguredFeature<>(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.DANDELION))));
        static final Holder<PlacedFeature> SECONDARY_PLACED_FEATURE = Holder.direct(new PlacedFeature(SECONDARY_CONFIGURED_FEATURE, List.of(BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.matchesBlocks(Blocks.AIR), BlockPredicate.matchesTag(new Vec3i(0, -1, 0), BlockTags.DIRT))))));

        public static void create(BootstrapContext<ConfiguredFeature<?, ?>> context) {
            context.register(CONFIGURED_WILD_CANOLA, addWildCropConfig(64, 6, 3, PRIMARY_PLACED_FEATURE, SECONDARY_PLACED_FEATURE, null));
        }

        private static ConfiguredFeature<?, ?> addWildCropConfig(int tries, int xzSpread, int ySpread, Holder<PlacedFeature> primaryFeature, Holder<PlacedFeature> secondaryFeature, @Nullable Holder<PlacedFeature> floorFeature) {
            return new ConfiguredFeature<>(ModBiomeFeatures.WILD_CROP.get(), new WildCropConfiguration(tries, xzSpread, ySpread, primaryFeature, secondaryFeature, floorFeature));
        }
    }

    private static class PlacedFeatures {
        public static void create(BootstrapContext<PlacedFeature> context) {
            context.register(PLACED_WILD_CANOLA, addFeaturePlacement(context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(CONFIGURED_WILD_CANOLA), RarityFilter.onAverageOnceEvery(100), PlacementUtils.HEIGHTMAP, InSquarePlacement.spread(), BiomeFilter.biome()));
        }

        private static PlacedFeature addFeaturePlacement(Holder<ConfiguredFeature<?, ?>> configuredFeature, net.minecraft.world.level.levelgen.placement.PlacementModifier... placementModifiers) {
            return new PlacedFeature(configuredFeature, List.of(placementModifiers));
        }
    }

    private static class BiomeModifiers {
        public static void create(BootstrapContext<BiomeModifier> context) {
            HolderSet<PlacedFeature> placedFeatures = HolderSet.direct(List.of(context.lookup(Registries.PLACED_FEATURE).getOrThrow(PLACED_WILD_CANOLA)));
            context.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, FrycooksDelight.modPrefix("wild_canola")),
                    addFeatureModifier(context, placedFeatures, FCDBiomeTags.CANOLA_SPAWN_IN, GenerationStep.Decoration.VEGETAL_DECORATION));
        }

        private static AddFeaturesBiomeModifier addFeatureModifier(BootstrapContext<BiomeModifier> context, HolderSet<PlacedFeature> placedSet, TagKey<Biome> biomeTag, GenerationStep.Decoration decoration) {
            return new AddFeaturesBiomeModifier(context.lookup(Registries.BIOME).getOrThrow(biomeTag), placedSet, decoration);
        }
    }

    private static class DamageSources {
        protected static void create(BootstrapContext<DamageType> context) {
            context.register(FCDDamageTypes.FRYING, FCDDamageTypes.fryingType());
        }
    }
}
