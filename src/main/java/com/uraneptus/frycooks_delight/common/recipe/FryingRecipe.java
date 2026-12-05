package com.uraneptus.frycooks_delight.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.uraneptus.frycooks_delight.core.registry.FCDRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * A deep frying recipe: one ingredient in a boiling oil cauldron turns into one or more results.
 * <p>
 * This is not a grid recipe - the cauldron looks the recipes up itself, so {@link #matches} is never
 * used and always reports {@code false}. {@link #isSpecial()} keeps it out of the recipe book.
 */
public class FryingRecipe implements Recipe<SingleRecipeInput> {
    public static final String NAME = "frying";

    public static final MapCodec<FryingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(FryingRecipe::getGroup),
            Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(FryingRecipe::ingredientList),
            ItemStack.CODEC.listOf().fieldOf("result").forGetter(FryingRecipe::resultList)
    ).apply(instance, FryingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FryingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, FryingRecipe::getGroup,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), FryingRecipe::ingredientList,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), FryingRecipe::resultList,
            FryingRecipe::new);

    private final String group;
    private final List<Ingredient> ingredients;
    private final List<ItemStack> results;

    public FryingRecipe(String group, List<Ingredient> ingredients, List<ItemStack> results) {
        this.group = group;
        this.ingredients = List.copyOf(ingredients);
        this.results = results.stream().map(ItemStack::copy).toList();
    }

    /**
     * @return the first (and by convention only) ingredient of this recipe, or {@link Ingredient#EMPTY}
     * when the recipe is malformed. Never {@code null}, never throws.
     */
    public Ingredient getPrimaryIngredient() {
        return this.ingredients.isEmpty() ? Ingredient.EMPTY : this.ingredients.get(0);
    }

    public boolean matchesIngredient(ItemStack stack) {
        return !stack.isEmpty() && this.getPrimaryIngredient().test(stack);
    }

    public List<ItemStack> getResults() {
        return this.results;
    }

    private List<Ingredient> ingredientList() {
        return this.ingredients;
    }

    private List<ItemStack> resultList() {
        return this.results;
    }

    /** @return {@code true} when every result stack of this recipe is empty / the recipe has no output. */
    public boolean hasNoResults() {
        return this.results.isEmpty() || this.results.stream().allMatch(ItemStack::isEmpty);
    }

    public static List<FryingRecipe> getRecipes(Level level) {
        return level.getRecipeManager().getAllRecipesFor(FCDRecipes.FRYING.get()).stream().map(RecipeHolder::value).toList();
    }

    /**
     * @return the first frying recipe whose ingredient matches {@code stack}, or {@code null}.
     * <p>
     * Iterates the recipe holders in place instead of copying the recipe list on every call: this runs for
     * every item entity inside a boiling cauldron on every tick.
     */
    public static FryingRecipe findFor(Level level, ItemStack stack) {
        for (RecipeHolder<FryingRecipe> holder : level.getRecipeManager().getAllRecipesFor(FCDRecipes.FRYING.get())) {
            FryingRecipe recipe = holder.value();
            if (recipe.matchesIngredient(stack) && !recipe.hasNoResults()) {
                return recipe;
            }
        }
        return null;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return this.getResultItem(registries).copy();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.results.isEmpty() ? ItemStack.EMPTY : this.results.get(0);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.copyOf(this.ingredients);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public String getGroup() {
        return this.group;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return FCDRecipes.FRYING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return FCDRecipes.FRYING.get();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }
}
