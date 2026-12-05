package com.uraneptus.frycooks_delight.data.server.loot;

import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.tag.CommonTags;

import java.util.Set;

/**
 * Block loot tables: the storage blocks drop themselves, the frying cauldron gives back a plain
 * cauldron and the canola crops follow Farmer's Delight's crop conventions (knife harvests leave
 * straw instead of seeds).
 */
public class FCDBlockLoot extends BlockLootSubProvider {
    private static final Set<Item> EXPLOSION_RESISTANT = Set.of();

    public FCDBlockLoot(HolderLookup.Provider registries) {
        super(EXPLOSION_RESISTANT, FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return FCDBlocks.BLOCKS.getEntries().stream().map(block -> (Block) block.get()).toList();
    }

    @Override
    protected void generate() {
        this.dropSelf(FCDBlocks.CANOLA_CRATE.get());
        this.dropSelf(FCDBlocks.LARD_BLOCK.get());
        this.dropOther(FCDBlocks.CANOLA_OIL_CAULDRON.get(), Blocks.CAULDRON);

        LootItemCondition.Builder grownCanola = LootItemBlockStatePropertyCondition.hasBlockStateProperties(FCDBlocks.CANOLA_PLANT.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, 7));
        this.add(FCDBlocks.CANOLA_PLANT.get(), this.createCropDrops(FCDBlocks.CANOLA_PLANT.get(), FCDItems.CANOLA.get(), FCDItems.CANOLA_SEEDS.get(), grownCanola));
        this.add(FCDBlocks.WILD_CANOLA.get(), createWildCropDrops(FCDBlocks.WILD_CANOLA.get(), FCDItems.CANOLA.get(), FCDItems.CANOLA_SEEDS.get()));
    }

    /**
     * A fully grown canola plant drops one to two canola; an immature one drops seeds, or straw when a
     * knife was used. A knife therefore costs the seeds but yields straw, exactly like Farmer's Delight crops.
     */
    @Override
    protected LootTable.Builder createCropDrops(Block cropBlock, Item grownCropItem, Item seedsItem, LootItemCondition.Builder dropGrownCropCondition) {
        return this.applyExplosionDecay(cropBlock, LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(grownCropItem)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .when(dropGrownCropCondition).otherwise(LootItem.lootTableItem(seedsItem)
                                .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(CommonTags.Items.TOOLS_KNIFE)).invert())
                                .otherwise(LootItem.lootTableItem(ModItems.STRAW.get())))
                ))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(seedsItem)
                                .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(CommonTags.Items.TOOLS_KNIFE)).invert())
                                .otherwise(LootItem.lootTableItem(ModItems.STRAW.get()))
                        ).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 3.0F))).when(dropGrownCropCondition)
                ));
    }

    /**
     * Wild canola: shears take the block itself, otherwise one to three seeds plus a canola.
     */
    protected LootTable.Builder createWildCropDrops(Block cropBlock, Item grownCropItem, Item seedsItem) {
        return this.applyExplosionDecay(cropBlock, LootTable.lootTable()
                .withPool(LootPool.lootPool().add(AlternativesEntry.alternatives(
                        LootItem.lootTableItem(cropBlock).when(HAS_SHEARS),
                        LootItem.lootTableItem(seedsItem).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))))
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(grownCropItem)).when(HAS_SHEARS.invert())));
    }
}
