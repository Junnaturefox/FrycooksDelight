package com.uraneptus.frycooks_delight.core.other;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.common.recipe.FryingRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.HashMap;
import java.util.Map;

public class FCDTextUtil {
    public static final Map<String, String> TRANSLATABLES = new HashMap<>();
    public static Component JEI_FRYING_TITLE;

    private FCDTextUtil() {}

    public static void init() {
        JEI_FRYING_TITLE = addModTranslatable("jei." + FryingRecipe.NAME, "Frying");
    }

    public static MutableComponent addTranslatable(String translatable, String translation) {
        TRANSLATABLES.put(translatable, translation);
        return Component.translatable(translatable);
    }

    public static MutableComponent addModTranslatable(String translatable, String translation) {
        return addTranslatable(FrycooksDelight.MOD_ID + "." + translatable, translation);
    }

    /** @return {@code title} and {@code description} components for an advancement, in that order. */
    public static MutableComponent[] addAdvancementTranslatables(String path, String titleTranslation, String descTranslation) {
        return new MutableComponent[]{
                addTranslatable(path + ".title", titleTranslation),
                addTranslatable(path + ".description", descTranslation)
        };
    }

    public static String createTranslation(String path) {
        StringBuilder builder = new StringBuilder();
        for (String part : path.split("_")) {
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return builder.toString();
    }
}
