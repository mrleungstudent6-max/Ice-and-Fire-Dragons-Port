package com.github.alexthe666.iceandfire.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;

import java.util.function.Predicate;

public class VillagerAIFearUntamed extends AvoidEntityGoal<LivingEntity> {

    public VillagerAIFearUntamed(PathfinderMob entityIn, Class<LivingEntity> avoidClass, float distance, double nearSpeedIn, double farSpeedIn, Predicate<LivingEntity> targetPredicate) {
        super(entityIn, avoidClass, distance, nearSpeedIn, farSpeedIn, targetPredicate);
    }

    private long nextCheck;

    /** Config (animalFearCheckInterval, 1 as in the original): with 20 about once a second, spread over the mobs */
    @Override
    public boolean canUse() {
        int interval = com.github.alexthe666.iceandfire.IafConfig.animalFearCheckInterval;
        if (interval <= 1) {
            return super.canUse();
        }
        long now = this.mob.level().getGameTime();
        if (now < this.nextCheck) {
            return false;
        }
        this.nextCheck = now + interval - interval / 4 + this.mob.getRandom().nextInt(interval / 2 + 1);
        return super.canUse();
    }
}
