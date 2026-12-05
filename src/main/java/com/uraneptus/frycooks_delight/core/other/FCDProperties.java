package com.uraneptus.frycooks_delight.core.other;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class FCDProperties {
    public static final BlockBehaviour.Properties CRATE = BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.0F, 3.0F).sound(SoundType.WOOD);
    public static final BlockBehaviour.Properties CANOLA_PLANT = BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT);
    public static final BlockBehaviour.Properties WILD_CANOLA = BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS);
    public static final BlockBehaviour.Properties HOT_GREASE = BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BROWN)
            .speedFactor(0.5F)
            .noCollission()
            .strength(100.0F)
            .noLootTable()
            .replaceable()
            .liquid()
            .pushReaction(PushReaction.DESTROY);
    public static final BlockBehaviour.Properties CANOLA_OIL_CAULDRON = BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).randomTicks();
    public static final BlockBehaviour.Properties LARD_BLOCK = BlockBehaviour.Properties.of().mapColor(MapColor.SAND).friction(0.98F).sound(SoundType.HONEY_BLOCK);

    public static final Item.Properties HOT_GREASE_BUCKET = new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1);

    public static final Item.Properties FRIED_POTATO = food(8, 0.25F);
    public static final Item.Properties PLAIN_DONUT = food(7, 0.2F);
    public static final Item.Properties FRIED_ONION_RING = food(4, 0.15F);
    public static final Item.Properties FRIED_FISH_SLICE = food(7, 0.35F);
    public static final Item.Properties FRIED_CHICKEN_LEG = food(6, 0.2F);
    public static final Item.Properties BURNT_MORSEL = new Item.Properties().food(new FoodProperties.Builder()
            .nutrition(1)
            .saturationModifier(0.0F)
            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 600), 0.5F)
            .build());

    private static Item.Properties food(int nutrition, float saturation) {
        return new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturation)
                .build());
    }
}
