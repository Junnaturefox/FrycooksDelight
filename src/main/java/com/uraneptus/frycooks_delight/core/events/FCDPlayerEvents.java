package com.uraneptus.frycooks_delight.core.events;

import com.uraneptus.frycooks_delight.core.other.FCDCriteriaTriggers;
import com.uraneptus.frycooks_delight.core.other.tags.FCDEntityTypeTags;
import com.uraneptus.frycooks_delight.core.other.tags.FCDItemTags;
import com.uraneptus.frycooks_delight.core.registry.FCDMobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Oiling entities with a bottle of oil: makes item frames invisible and oils animals.
 * Cauldron handling does <em>not</em> live here - see {@code CanolaOilCauldronBlock}'s interaction maps.
 */
public final class FCDPlayerEvents {
    private FCDPlayerEvents() {}

    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(FCDItemTags.OILS)) {
            return;
        }
        Entity target = event.getTarget();
        Player player = event.getEntity();

        if (target instanceof ItemFrame && player.isShiftKeyDown()) {
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
            event.setCanceled(true);
            if (!event.getLevel().isClientSide) {
                target.setInvisible(true);
                emptyOilBottle(player, event.getHand(), stack);
            }
            return;
        }

        if (target instanceof LivingEntity living && living.getType().is(FCDEntityTypeTags.CAN_BE_OILED)) {
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
            event.setCanceled(true);
            if (event.getLevel().isClientSide) {
                return;
            }
            if (living.getType().is(FCDEntityTypeTags.PANIC_WHEN_OILED) && player instanceof ServerPlayer serverPlayer) {
                FCDCriteriaTriggers.OILED_PIG.trigger(serverPlayer);
            }
            living.addEffect(new MobEffectInstance(FCDMobEffects.OILED, 6000));
            emptyOilBottle(player, event.getHand(), stack);
        }
    }

    private static void emptyOilBottle(Player player, InteractionHand hand, ItemStack stack) {
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
        player.level().playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
