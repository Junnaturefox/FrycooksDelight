package com.uraneptus.frycooks_delight.common;

import com.uraneptus.frycooks_delight.core.other.tags.FCDItemTags;
import com.uraneptus.frycooks_delight.core.registry.FCDItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;

/**
 * Shared rules for "what happens to an item that ends up in hot oil".
 * Both the frying cauldron and the hot grease fluid use these so the two never drift apart.
 */
public final class FryingUtil {
    private FryingUtil() {}

    /** Items the oil destroys outright (banner patterns, or anything in the {@code oil_destroys} tag). */
    public static boolean isDestroyedByOil(ItemStack stack) {
        return stack.is(FCDItemTags.OIL_DESTROYS) || stack.getItem() instanceof BannerPatternItem;
    }

    /** Items that are food for the fryer: edible, a spawn egg, or explicitly tagged as burning to a morsel. */
    public static boolean canBeFried(ItemStack stack) {
        return stack.has(DataComponents.FOOD) || stack.is(FCDItemTags.BURNS_TO_MORSEL) || stack.getItem() instanceof SpawnEggItem;
    }

    public static ItemStack burntMorsel(int count) {
        return new ItemStack(FCDItems.BURNT_MORSEL.get(), count);
    }

    /**
     * Spawns a fried result next to the oil and plays the sizzling sound.
     * <p>
     * The stack is thrown out with an upward and sideways impulse on purpose: an item that just drops out
     * of the oil would fall straight back into the cauldron, get fried (or burnt) again and loop forever.
     */
    public static void spawnFriedItem(Level level, BlockPos pos, ItemStack stack, float volume) {
        if (stack.isEmpty()) {
            return;
        }
        RandomSource random = level.getRandom();
        ItemEntity itemEntity = new ItemEntity(level,
                pos.getX() + 0.5,
                pos.getY() + 1.0,
                pos.getZ() + 0.5,
                stack);
        itemEntity.setDeltaMovement(
                (random.nextDouble() - 0.5) * 0.35,
                0.4,
                (random.nextDouble() - 0.5) * 0.35);
        itemEntity.setDefaultPickUpDelay();
        level.addFreshEntity(itemEntity);
        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, volume, 1.0F);
    }

    public static void playExtinguishSound(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
