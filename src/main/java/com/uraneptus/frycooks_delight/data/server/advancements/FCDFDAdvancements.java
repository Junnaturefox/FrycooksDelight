package com.uraneptus.frycooks_delight.data.server.advancements;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.core.other.FCDCriteriaTriggers;
import com.uraneptus.frycooks_delight.core.other.FCDTextUtil;
import com.uraneptus.frycooks_delight.core.other.tags.FCDItemTags;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.FarmersDelight;

import java.util.function.Consumer;

/**
 * The three Farmer's Delight styled advancements of this mod: they hang off FD's root, use the
 * {@code advancements.farmersdelight.*} translation keys and a single task criterion each.
 */
public class FCDFDAdvancements implements AdvancementProvider.AdvancementGenerator {
    private static final ResourceLocation PARENT = ResourceLocation.fromNamespaceAndPath(FarmersDelight.MODID, "main/root");
    private static final String PATH = "advancements.farmersdelight.";

    //Advancement definitions
    private static final String FIRST_FRY_NAME = "first_fry";
    private static Component[] FIRST_FRY_ADV;
    private static final String FRYING_ICE_NAME = "frying_ice";
    private static Component[] FRYING_ICE_ADV;
    private static final String ILLEGAL_IN_MINNESOTA_NAME = "illegal_in_minnesota";
    private static Component[] ILLEGAL_IN_MINNESOTA_ADV;

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {
        AdvancementHolder FIRST_FRY = createAdv(FIRST_FRY_NAME, null, AdvancementType.TASK, FCDItems.FRIED_POTATO.get(), FIRST_FRY_ADV, "first_fry", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(FCDItemTags.IS_FRIED).build()), null, saver, existingFileHelper);
        AdvancementHolder FRYING_ICE = createAdv(FRYING_ICE_NAME, null, AdvancementType.TASK, FCDItems.HOT_GREASE_BUCKET.get(), FRYING_ICE_ADV, "frying_ice", FCDCriteriaTriggers.FRYING_ICE.instance(), null, saver, existingFileHelper);
        AdvancementHolder ILLEGAL_IN_MINNESOTA = createAdv(ILLEGAL_IN_MINNESOTA_NAME, null, AdvancementType.TASK, FCDItems.CANOLA_OIL.get(), ILLEGAL_IN_MINNESOTA_ADV, "oiled_pig", FCDCriteriaTriggers.OILED_PIG.instance(), null, saver, existingFileHelper);
    }

    public AdvancementHolder createAdv(String advName, @Nullable AdvancementHolder parentAdvancement, AdvancementType type, ItemLike displayItem, Component[] titleDesc, String criterionName, @Nullable Criterion<?> criterion, @Nullable AdvancementRewards.Builder reward, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {
        return createAdvBuilder(parentAdvancement, type, displayItem, titleDesc, criterionName, criterion, reward).save(saver, FrycooksDelight.modPrefix("main/" + advName), existingFileHelper);
    }

    public Advancement.Builder createAdvBuilder(@Nullable AdvancementHolder parentAdvancement, AdvancementType type, ItemLike displayItem, Component[] titleDesc, String criterionName, @Nullable Criterion<?> criterion, @Nullable AdvancementRewards.Builder reward) {
        Advancement.Builder builder = Advancement.Builder.advancement().display(displayItem, titleDesc[0], titleDesc[1], null, type, true, true, false)
                .requirements(AdvancementRequirements.Strategy.OR);
        if (criterion != null) {
            builder.addCriterion(criterionName, criterion);
        }
        if (reward != null) {
            builder.rewards(reward.build());
        }
        if (parentAdvancement == null) {
            builder.parent(PARENT);
        } else builder.parent(parentAdvancement);

        return builder;
    }

    public static void initAdvancementTranslations() {
        FIRST_FRY_ADV = FCDTextUtil.addAdvancementTranslatables(PATH + FIRST_FRY_NAME, "Now You're Cooking With Oil!", "Fry your first item in an cauldron of canola oil");
        FRYING_ICE_ADV = FCDTextUtil.addAdvancementTranslatables(PATH + FRYING_ICE_NAME, "Deep Fried Ice", "Throw ice or snow in a cauldron of hot canola oil");
        ILLEGAL_IN_MINNESOTA_ADV = FCDTextUtil.addAdvancementTranslatables(PATH + ILLEGAL_IN_MINNESOTA_NAME, "Illegal in Minnesota", "Cover a pig or a hoglin in oil");
    }
}
