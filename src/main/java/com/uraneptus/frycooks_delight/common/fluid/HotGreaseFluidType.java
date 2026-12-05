package com.uraneptus.frycooks_delight.common.fluid;

import com.uraneptus.frycooks_delight.FrycooksDelight;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

public class HotGreaseFluidType extends FluidType {
    public static final ResourceLocation UNDERWATER_LOCATION = FrycooksDelight.modPrefix("textures/misc/hot_grease_inside.png");

    public HotGreaseFluidType() {
        super(Properties.create()
                .canSwim(false)
                .canDrown(false)
                .density(3000)
                .viscosity(6000)
                .temperature(9000)
                .motionScale(0.000233D)
                .pathType(PathType.LAVA)
                .adjacentPathType(null));
    }

    @Override
    public void setItemMovement(ItemEntity entity) {
        Vec3 movement = entity.getDeltaMovement();
        entity.setDeltaMovement(movement.x * 0.95, movement.y + (movement.y < 0.06 ? 5.0E-4 : 0.0), movement.z * 0.95);
    }
}
