package com.uraneptus.frycooks_delight.jei;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.common.recipe.FryingRecipe;
import com.uraneptus.frycooks_delight.core.other.FCDTextUtil;
import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class FryingRecipeCategory implements IRecipeCategory<FryingRecipe> {
    private static final int WIDTH = 54;
    private static final int HEIGHT = 60;

    private final IDrawable background;
    private final IDrawable icon;

    public FryingRecipeCategory(IGuiHelper helper) {
        this.background = helper.createDrawable(FrycooksDelight.modPrefix("textures/gui/jei_frying.png"), 0, 0, WIDTH, HEIGHT);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(FCDBlocks.CANOLA_OIL_CAULDRON.get()));
    }

    @Override
    public RecipeType<FryingRecipe> getRecipeType() {
        return JEIPlugin.JEI_FRYING_RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return FCDTextUtil.JEI_FRYING_TITLE;
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder layout, FryingRecipe recipe, IFocusGroup focuses) {
        layout.addSlot(RecipeIngredientRole.INPUT, 1, 1).addIngredients(recipe.getPrimaryIngredient());
        layout.addSlot(RecipeIngredientRole.OUTPUT, 37, 24).addItemStacks(recipe.getResults());
    }

    @Override
    public void draw(FryingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        guiGraphics.renderItem(new ItemStack(FCDBlocks.CANOLA_OIL_CAULDRON.get()), 0, 23);
    }
}
