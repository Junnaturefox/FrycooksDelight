package com.uraneptus.frycooks_delight.common.fluid;

import com.uraneptus.frycooks_delight.client.OilBubbleOptions;
import com.uraneptus.frycooks_delight.core.other.tags.FCDFluidTags;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

public abstract class HotGreaseFluid extends BaseFlowingFluid {

    protected HotGreaseFluid(Properties properties) {
        super(properties);
    }

    @Override
    protected void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random) {
        for (int i = 0; i < 2; i++) {
            double x = pos.getX() + 0.125 + 0.75 * random.nextFloat();
            double y = pos.getY() + this.getHeight(state, level, pos);
            double z = pos.getZ() + 0.125 + 0.75 * random.nextFloat();
            level.addParticle(new OilBubbleOptions(Vec3.fromRGB24(5848363).toVector3f()), x, y, z, 0.0, 0.02, 0.0);
        }
    }

    @Override
    public boolean isSame(Fluid fluid) {
        return fluid.is(FCDFluidTags.HOT_GREASE_FLUID);
    }

    @Override
    public Item getBucket() {
        return FCDItems.HOT_GREASE_BUCKET.get();
    }

    public static class Flowing extends HotGreaseFluid {
        public Flowing(Properties properties) {
            super(properties);
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }

    public static class Source extends HotGreaseFluid {
        public Source(Properties properties) {
            super(properties);
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }
}
