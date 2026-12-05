package com.uraneptus.frycooks_delight.core.registry;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.common.blocks.CanolaOilCauldronBlock;
import com.uraneptus.frycooks_delight.common.blocks.CanolaPlantBlock;
import com.uraneptus.frycooks_delight.common.blocks.HotGreaseFluidBlock;
import com.uraneptus.frycooks_delight.common.blocks.LardBlock;
import com.uraneptus.frycooks_delight.core.other.FCDProperties;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import vectorwing.farmersdelight.common.block.WildCropBlock;

public class FCDBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FrycooksDelight.MOD_ID);

    public static final DeferredBlock<Block> CANOLA_CRATE = BLOCKS.registerBlock("canola_crate", Block::new, FCDProperties.CRATE);
    public static final DeferredBlock<CanolaPlantBlock> CANOLA_PLANT = BLOCKS.registerBlock("canola_plant", CanolaPlantBlock::new, FCDProperties.CANOLA_PLANT);
    public static final DeferredBlock<WildCropBlock> WILD_CANOLA = BLOCKS.registerBlock("wild_canola",
            properties -> new WildCropBlock(MobEffects.MOVEMENT_SPEED, 6, properties), FCDProperties.WILD_CANOLA);
    public static final DeferredBlock<HotGreaseFluidBlock> HOT_GREASE = BLOCKS.registerBlock("hot_grease",
            properties -> new HotGreaseFluidBlock(FCDFluids.HOT_GREASE_SOURCE.get(), properties), FCDProperties.HOT_GREASE);
    public static final DeferredBlock<CanolaOilCauldronBlock> CANOLA_OIL_CAULDRON = BLOCKS.registerBlock("canola_oil_cauldron",
            CanolaOilCauldronBlock::new, FCDProperties.CANOLA_OIL_CAULDRON);
    public static final DeferredBlock<LardBlock> LARD_BLOCK = BLOCKS.registerBlock("lard_block", LardBlock::new, FCDProperties.LARD_BLOCK);
}
