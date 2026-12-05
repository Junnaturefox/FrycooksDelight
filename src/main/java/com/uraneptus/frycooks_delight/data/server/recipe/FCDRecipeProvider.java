package com.uraneptus.frycooks_delight.data.server.recipe;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.core.other.tags.FCDItemTags;
import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import vectorwing.farmersdelight.client.recipebook.CookingPotRecipeBookTab;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.tag.CommonTags;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;
import vectorwing.farmersdelight.data.builder.CuttingBoardRecipeBuilder;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@SuppressWarnings("SameParameterValue")
public class FCDRecipeProvider extends RecipeProvider {

    public FCDRecipeProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
        super(packOutput, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        // Explicit id: the result-derived default would land in the vanilla namespace and overwrite the
        // dandelion -> yellow dye recipe.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.YELLOW_DYE).requires(FCDItems.CANOLA.get()).unlockedBy(getHasName(FCDItems.CANOLA.get()), has(FCDItems.CANOLA.get())).save(recipeOutput, FrycooksDelight.modPrefix("yellow_dye_from_canola"));
        packableBlockRecipes(FCDItems.CANOLA, FCDBlocks.CANOLA_CRATE.get().asItem(), recipeOutput);
        // Both cutting board recipes yield canola seeds, so they need explicit ids instead of the
        // result-derived default, which would collide.
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(FCDItems.CANOLA.get()), Ingredient.of(CommonTags.Items.TOOLS_KNIFE), FCDItems.CANOLA_SEEDS.get(), 2).addResult(Items.YELLOW_DYE, 1).save(recipeOutput, FrycooksDelight.modPrefix("cutting/canola"));
        CookingPotRecipeBuilder.cookingPotRecipe(FCDItems.CANOLA_OIL.get(), 1, 200, 1.0F, Items.GLASS_BOTTLE).addIngredient(FCDItems.CANOLA_SEEDS.get(), 3).unlockedBy(getHasName(FCDItems.CANOLA_SEEDS.get()), has(FCDItems.CANOLA_SEEDS.get())).setRecipeBookTab(CookingPotRecipeBookTab.MISC).save(recipeOutput, FrycooksDelight.modPrefix("cooking/canola_oil"));
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(FCDBlocks.WILD_CANOLA.get()), Ingredient.of(CommonTags.Items.TOOLS_KNIFE), FCDItems.CANOLA_SEEDS.get(), 1).addResultWithChance(Items.YELLOW_DYE, 0.5F).save(recipeOutput, FrycooksDelight.modPrefix("cutting/wild_canola"));
        packableBlockRecipes(FCDItems.LARD, FCDBlocks.LARD_BLOCK.get().asItem(), recipeOutput);
        FryingRecipeBuilder.frying(FCDItems.FRIED_POTATO.get()).requires(Items.POTATO).save(recipeOutput);
        FryingRecipeBuilder.frying(FCDItems.PLAIN_DONUT.get()).requires(ModItems.WHEAT_DOUGH.get()).save(recipeOutput);
        FryingRecipeBuilder.frying(FCDItems.FRIED_CHICKEN_LEG.get()).requires(ModItems.CHICKEN_CUTS.get()).save(recipeOutput, "_from_chicken_cuts");
        FryingRecipeBuilder.frying(FCDItems.FRIED_CHICKEN_LEG.get()).extraResult(FCDItems.BURNT_MORSEL.get()).requires(Items.CHICKEN).save(recipeOutput, "_from_chicken");
        FryingRecipeBuilder.frying(FCDItems.FRIED_FISH_SLICE.get()).requires(FCDItemTags.FISH_SLICES).save(recipeOutput, "_from_slice");
        FryingRecipeBuilder.frying(FCDItems.FRIED_FISH_SLICE.get()).extraResult(FCDItems.BURNT_MORSEL.get()).requires(FCDItemTags.HAS_FISH_SLICE).save(recipeOutput, "_from_fish");
        FryingRecipeBuilder.frying(FCDItems.FRIED_ONION_RING.get(), 2).requires(ModItems.ONION.get()).save(recipeOutput);
    }

    protected static void packableBlockRecipes(Supplier<? extends ItemLike> unpacked, ItemLike packed, RecipeOutput recipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, packed).define('#', unpacked.get()).pattern("## ").pattern("## ")
                .unlockedBy(getHasName(unpacked.get()), has(unpacked.get())).save(recipeOutput);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, unpacked.get(), 4).requires(packed)
                .unlockedBy(getHasName(packed), has(packed)).save(recipeOutput);
    }
}
