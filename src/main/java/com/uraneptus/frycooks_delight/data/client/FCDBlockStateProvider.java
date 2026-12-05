package com.uraneptus.frycooks_delight.data.client;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.common.blocks.CanolaOilCauldronBlock;
import com.uraneptus.frycooks_delight.core.registry.FCDBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import static com.uraneptus.frycooks_delight.data.FCDDatagenUtil.GENERATED;
import static com.uraneptus.frycooks_delight.data.FCDDatagenUtil.LAYER0;
import static com.uraneptus.frycooks_delight.data.FCDDatagenUtil.fdBlockLocation;
import static com.uraneptus.frycooks_delight.data.FCDDatagenUtil.modBlockLocation;
import static com.uraneptus.frycooks_delight.data.FCDDatagenUtil.name;
import static com.uraneptus.frycooks_delight.data.FCDDatagenUtil.vanillaBlockLocation;

/**
 * Blockstates and block models. Everything here is a straightforward port of the 1.20.1 provider,
 * with one fix: the canola stages now use {@code farmersdelight:block/template_crop_cross}, which is
 * the name Farmer's Delight 1.3.x uses for the crop template ({@code block/crop_cross} no longer exists).
 */
public class FCDBlockStateProvider extends BlockStateProvider {
    /** Farmer's Delight's cross-shaped crop template, renamed in FD 1.3.x. */
    private static final ResourceLocation CROP_CROSS = fdBlockLocation("template_crop_cross");

    public FCDBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FrycooksDelight.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        crateBlock(FCDBlocks.CANOLA_CRATE.get(), "canola");
        stageCropBlock(FCDBlocks.CANOLA_PLANT.get());
        wildCropBlock(FCDBlocks.WILD_CANOLA.get());
        canolaCauldronBlock(FCDBlocks.CANOLA_OIL_CAULDRON.get());
        basicBlock(FCDBlocks.LARD_BLOCK.get());
    }

    /** Plain cube block that reuses its own block texture for the inventory model. */
    private void basicBlock(Block block) {
        simpleBlock(block);
        simpleBlockItem(block, new ModelFile.ExistingModelFile(blockTexture(block), models().existingFileHelper));
    }

    /** A crate: sides and top from the crop, bottom from Farmer's Delight's shared crate bottom. */
    private void crateBlock(Block block, String cropName) {
        simpleBlock(block, models().cubeBottomTop(
                name(block),
                modBlockLocation(cropName + "_crate_side"),
                fdBlockLocation("crate_bottom"),
                modBlockLocation(cropName + "_crate_top")));

        simpleBlockItem(block, new ModelFile.ExistingModelFile(blockTexture(block), models().existingFileHelper));
    }

    /** One cross model per growth stage, cut out so the transparent pixels of the texture stay transparent. */
    private void stageCropBlock(Block block) {
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(CropBlock.AGE);
            ModelFile model = models().withExistingParent(name(block) + age, CROP_CROSS)
                    .renderType("cutout")
                    .texture("cross", modBlockLocation(name(block) + age));

            return ConfiguredModel.builder().modelFile(model).build();
        });
    }

    /** Wild crops are a flat cross block plus an item sprite taken from the same block texture. */
    private void wildCropBlock(Block block) {
        simpleBlock(block, models().cross(name(block), modBlockLocation(name(block))).renderType("cutout"));
        itemModels().getBuilder(name(block))
                .parent(new ModelFile.UncheckedModelFile(GENERATED))
                .texture(LAYER0, modBlockLocation(name(block)));
    }

    /**
     * The frying cauldron: 9 oil stages times the 3 vanilla fill levels. Model names follow the
     * original scheme ({@code canola_oil_cauldron_oil_stage_N_levelM} / {@code ..._full}); the full
     * cauldron needs a resprited vanilla model, the other two levels reuse the vanilla templates.
     */
    private void canolaCauldronBlock(Block block) {
        getVariantBuilder(block).forAllStates(state -> {
            int level = state.getValue(CanolaOilCauldronBlock.LEVEL);
            int oilStage = state.getValue(CanolaOilCauldronBlock.OIL_STAGE);

            String levelSuffix = switch (level) {
                case 1 -> "_level1";
                case 2 -> "_level2";
                case 3 -> "_full";
                default -> "";
            };

            ResourceLocation template = level == 3
                    ? modBlockLocation("fcd_template_cauldron_full")
                    : vanillaBlockLocation("template_cauldron" + levelSuffix);
            String oilStageSuffix = "_oil_stage_" + oilStage;
            String modelName = name(block) + oilStageSuffix + levelSuffix;
            ResourceLocation cauldron = vanillaBlockLocation(name(Blocks.CAULDRON));
            ResourceLocation content = oilStage == 9 ? modBlockLocation("lard_block") : modBlockLocation("canola_oil" + oilStage);

            ModelFile model = models().withExistingParent(modelName, template)
                    .texture("bottom", cauldron.withSuffix("_bottom"))
                    .texture("content", content)
                    .texture("inside", cauldron.withSuffix("_inner"))
                    .texture("particle", cauldron.withSuffix("_side"))
                    .texture("side", cauldron.withSuffix("_side"))
                    .texture("top", cauldron.withSuffix("_top"));

            return ConfiguredModel.builder().modelFile(model).build();
        });

        // The item points at the boiling, full cauldron so the inventory icon shows hot oil.
        simpleBlockItem(block, new ModelFile.ExistingModelFile(
                modBlockLocation(name(block) + "_oil_stage_1_full"), models().existingFileHelper));
    }
}
