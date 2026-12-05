package com.uraneptus.frycooks_delight.data.client;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.core.other.FCDTextUtil;
import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import com.uraneptus.frycooks_delight.core.registry.FCDDamageTypes;
import com.uraneptus.frycooks_delight.core.registry.FCDFluids;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import com.uraneptus.frycooks_delight.core.registry.FCDMobEffects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.LanguageProvider;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * en_us translations. Item and block names are derived from their registry path, mob effects, fluid
 * types and the death message use their own translation keys, and everything the mod registers into
 * {@link FCDTextUtil#TRANSLATABLES} (creative tab, JEI title, advancement titles) is copied verbatim.
 */
public class FCDLangProvider extends LanguageProvider {
    /** Advancement translation keys live in Farmer's Delight's namespace, see the original 1.20.1 lang file. */
    private static final String ADVANCEMENT_PREFIX = "advancements.farmersdelight.";

    public FCDLangProvider(PackOutput output) {
        super(output, FrycooksDelight.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        FCDItems.ITEMS.getEntries().forEach(this::forItem);
        forBlock(FCDBlocks.CANOLA_PLANT);
        FCDTextUtil.TRANSLATABLES.forEach(this::add);

        add(FCDMobEffects.OILED.get().getDescriptionId(), "Oiled");
        add(FCDFluids.HOT_GREASE_FLUID_TYPE.get().getDescriptionId(), "Hot Grease");
        add("death.attack." + FCDDamageTypes.FRYING_MESSAGE_ID, "%1$s was fried to a delicious crisp");

        // The advancement generator pushes these into FCDTextUtil.TRANSLATABLES as well; only add the
        // fallback when it has not run yet so the language provider never crashes on a duplicate key.
        addAdvancement("first_fry", "Now You're Cooking With Oil!", "Fry your first item in an cauldron of canola oil");
        addAdvancement("frying_ice", "Deep Fried Ice", "Throw ice or snow in a cauldron of hot canola oil");
        addAdvancement("illegal_in_minnesota", "Illegal in Minnesota", "Cover a pig or a hoglin in oil");
    }

    private void forItem(Supplier<? extends Item> item) {
        addItem(item, FCDTextUtil.createTranslation(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item.get())).getPath()));
    }

    private void forBlock(Supplier<? extends Block> block) {
        addBlock(block, FCDTextUtil.createTranslation(Objects.requireNonNull(BuiltInRegistries.BLOCK.getKey(block.get())).getPath()));
    }

    private void addAdvancement(String path, String title, String description) {
        String key = ADVANCEMENT_PREFIX + path;
        if (!FCDTextUtil.TRANSLATABLES.containsKey(key + ".title")) {
            add(key + ".title", title);
        }
        if (!FCDTextUtil.TRANSLATABLES.containsKey(key + ".description")) {
            add(key + ".description", description);
        }
    }
}
