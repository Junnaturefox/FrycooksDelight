package com.uraneptus.frycooks_delight.data.server.recipe;

import com.google.common.collect.Lists;
import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.common.recipe.FryingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds {@code frycooks_delight:frying} recipes.
 * <p>
 * Since 1.21.1 recipes are codec based, so this builder no longer writes JSON itself: it accumulates
 * the ingredients/results and hands a ready {@link FryingRecipe} to the {@link RecipeOutput}, which
 * serializes it through the recipe's own codec (results become {@code {"id": ..., "count": n}}).
 */
@SuppressWarnings({"unused", "UnusedReturnValue"})
public class FryingRecipeBuilder {
    private final List<Ingredient> ingredients = Lists.newArrayList();
    private final List<ItemStack> results = new ArrayList<>();
    private String recipeGroup;

    private FryingRecipeBuilder(ItemLike primaryItem, int count) {
        this.results.add(0, new ItemStack(primaryItem, count));
    }

    public static FryingRecipeBuilder frying(ItemLike primaryItem) {
        return frying(primaryItem, 1);
    }

    public static FryingRecipeBuilder frying(ItemLike primaryItem, int count) {
        return new FryingRecipeBuilder(primaryItem, count);
    }

    public FryingRecipeBuilder extraResult(ItemLike item) {
        return extraResult(item, 1);
    }

    public FryingRecipeBuilder extraResult(ItemLike item, int count) {
        this.results.add(new ItemStack(item, count));
        return this;
    }

    public FryingRecipeBuilder requires(TagKey<Item> tag) {
        return this.requires(Ingredient.of(tag));
    }

    public FryingRecipeBuilder requires(ItemLike item) {
        return this.requires(item, 1);
    }

    public FryingRecipeBuilder requires(ItemLike item, int quantity) {
        for (int i = 0; i < quantity; ++i) {
            this.requires(Ingredient.of(item));
        }
        return this;
    }

    public FryingRecipeBuilder requires(Ingredient ingredient) {
        return this.requires(ingredient, 1);
    }

    public FryingRecipeBuilder requires(Ingredient ingredient, int quantity) {
        for (int i = 0; i < quantity; ++i) {
            this.ingredients.add(ingredient);
        }
        return this;
    }

    public FryingRecipeBuilder group(String groupName) {
        this.recipeGroup = groupName;
        return this;
    }

    public void save(RecipeOutput recipeOutput) {
        save(recipeOutput, "");
    }

    /**
     * @param suffix appended to the result's path, so a second recipe for the same result needs one
     *               (e.g. {@code "_from_chicken_cuts"}).
     */
    public void save(RecipeOutput recipeOutput, String suffix) {
        ResourceLocation resultLocation = BuiltInRegistries.ITEM.getKey(this.results.get(0).getItem());
        ResourceLocation id = FrycooksDelight.modPrefix("frying/" + resultLocation.getPath() + suffix);
        FryingRecipe recipe = new FryingRecipe(this.recipeGroup == null ? "" : this.recipeGroup, this.ingredients, this.results);
        recipeOutput.accept(id, recipe, null);
    }
}
