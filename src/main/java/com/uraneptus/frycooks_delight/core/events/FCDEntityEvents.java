package com.uraneptus.frycooks_delight.core.events;

import com.uraneptus.frycooks_delight.common.entity.OilPanicGoal;
import com.uraneptus.frycooks_delight.core.other.tags.FCDEntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

public final class FCDEntityEvents {
    private FCDEntityEvents() {}

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof PathfinderMob mob && mob.getType().is(FCDEntityTypeTags.PANIC_WHEN_OILED)) {
            mob.goalSelector.addGoal(0, new OilPanicGoal(mob));
        }
    }
}
