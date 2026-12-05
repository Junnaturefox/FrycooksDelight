package com.uraneptus.frycooks_delight.core.registry;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import com.uraneptus.frycooks_delight.common.fluid.HotGreaseFluid;
import com.uraneptus.frycooks_delight.common.fluid.HotGreaseFluidType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class FCDFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, FrycooksDelight.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, FrycooksDelight.MOD_ID);

    public static final DeferredHolder<FluidType, HotGreaseFluidType> HOT_GREASE_FLUID_TYPE = FLUID_TYPES.register("hot_grease", HotGreaseFluidType::new);

    // The fluid properties are only read when the registry entries are built, so the two holders below may be
    // referenced through the class name (qualified) before they are assigned.
    public static final DeferredHolder<Fluid, FlowingFluid> HOT_GREASE_SOURCE = FLUIDS.register("hot_grease", () -> new HotGreaseFluid.Source(FCDFluids.HOT_GREASE_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> HOT_GREASE_FLOWING = FLUIDS.register("hot_grease_flowing", () -> new HotGreaseFluid.Flowing(FCDFluids.HOT_GREASE_PROPERTIES));

    public static final BaseFlowingFluid.Properties HOT_GREASE_PROPERTIES = new BaseFlowingFluid.Properties(HOT_GREASE_FLUID_TYPE, HOT_GREASE_SOURCE, HOT_GREASE_FLOWING)
            .bucket(() -> FCDItems.HOT_GREASE_BUCKET.get())
            .block(FCDBlocks.HOT_GREASE);
}
