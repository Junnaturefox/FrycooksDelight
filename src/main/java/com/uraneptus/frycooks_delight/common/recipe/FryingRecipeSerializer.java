package com.uraneptus.frycooks_delight.common.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class FryingRecipeSerializer implements RecipeSerializer<FryingRecipe> {

    @Override
    public MapCodec<FryingRecipe> codec() {
        return FryingRecipe.CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, FryingRecipe> streamCodec() {
        return FryingRecipe.STREAM_CODEC;
    }
}
