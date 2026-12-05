package com.uraneptus.frycooks_delight.common.blocks;

import com.mojang.serialization.MapCodec;
import com.uraneptus.frycooks_delight.common.FryingUtil;
import com.uraneptus.frycooks_delight.core.other.tags.FCDEntityTypeTags;
import com.uraneptus.frycooks_delight.core.registry.FCDDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * The hot grease fluid block. Everything that swims in it burns, items thrown in burn to a morsel.
 */
public class HotGreaseFluidBlock extends LiquidBlock {

    public HotGreaseFluidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public MapCodec<LiquidBlock> codec() {
        return LiquidBlock.CODEC;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide) {
            return;
        }
        if (entity instanceof LivingEntity living && !living.getType().is(FCDEntityTypeTags.FRYING_IMMUNE_ENTITY_TYPES)) {
            living.hurt(FCDDamageTypes.frying(level), 1.0F);
        }
        if (entity instanceof ItemEntity itemEntity) {
            ItemStack stack = itemEntity.getItem();
            if (FryingUtil.isDestroyedByOil(stack)) {
                itemEntity.discard();
                FryingUtil.playExtinguishSound(level, pos);
            } else if (FryingUtil.canBeFried(stack)) {
                int count = stack.getCount();
                itemEntity.discard();
                FryingUtil.spawnFriedItem(level, pos, FryingUtil.burntMorsel(count), 1.0F);
            }
        }
    }
}
