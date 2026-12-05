package com.uraneptus.frycooks_delight.common.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * The "Oiled" mob effect: slippery, slightly faster movement.
 */
public class OiledEffect extends MobEffect {
    public static final ResourceLocation SPEED_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("frycooks_delight", "oiled_speed");

    public OiledEffect() {
        super(MobEffectCategory.BENEFICIAL, 16242474);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_ID, 0.5F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
