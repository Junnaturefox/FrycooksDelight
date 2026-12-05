package com.uraneptus.frycooks_delight.common.entity;

import com.uraneptus.frycooks_delight.core.registry.FCDMobEffects;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Panic goal for animals that are afraid of being oiled: they run to a random nearby position.
 */
public class OilPanicGoal extends Goal {
    private static final double SPEED_MODIFIER = 1.25D;

    private final PathfinderMob mob;
    private double targetX;
    private double targetY;
    private double targetZ;

    public OilPanicGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return this.mob.hasEffect(FCDMobEffects.OILED) && this.findRandomPosition();
    }

    @Override
    public boolean canContinueToUse() {
        // Keep running while the mob is still oiled and still has somewhere to go; re-rolling a random
        // destination every tick would make the mob jitter in place.
        return this.mob.hasEffect(FCDMobEffects.OILED) && !this.mob.getNavigation().isDone();
    }

    private boolean findRandomPosition() {
        Vec3 pos = DefaultRandomPos.getPos(this.mob, 10, 5);
        if (pos == null) {
            return false;
        }
        this.targetX = pos.x;
        this.targetY = pos.y;
        this.targetZ = pos.z;
        return true;
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, SPEED_MODIFIER);
    }
}
