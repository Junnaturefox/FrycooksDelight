package com.uraneptus.frycooks_delight.core.registry;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.common.recipe.FryingRecipe;
import com.uraneptus.frycooks_delight.common.recipe.FryingRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class FCDRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, FrycooksDelight.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, FrycooksDelight.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<FryingRecipe>> FRYING =
            RECIPE_TYPES.register(FryingRecipe.NAME, () -> RecipeType.simple(FrycooksDelight.modPrefix(FryingRecipe.NAME)));

    public static final DeferredHolder<RecipeSerializer<?>, FryingRecipeSerializer> FRYING_SERIALIZER =
            RECIPE_SERIALIZERS.register(FryingRecipe.NAME, FryingRecipeSerializer::new);
}
