package com.github.alexthe666.iceandfire.entity.util;

import com.github.alexthe666.iceandfire.citadel.animation.IAnimatedEntity;
import com.github.alexthe666.iceandfire.IafConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Performance mode: a wild creature that stands or sleeps with no player near and nothing to do is awake for 20 ticks out
 * of 79 only (79 is a prime: checks on every 20th or 50th tick still come round). Whatever happens to it wakes it at once.
 */
public final class FarRest {
    public static final int NEAR = 64;
    private static final int CYCLE = 79;
    private static final int AWAKE = 20;

    private FarRest() {
    }

    public static boolean rests(Mob mob) {
        if (!IafConfig.farCreaturesRest || mob.level().isClientSide() || mob.tickCount < CYCLE || Math.floorMod(mob.tickCount + mob.getId(), CYCLE) < AWAKE) {
            return false;
        }
        if (!mob.isAlive() || !mob.onGround() || mob.isInWater() || mob.isOnFire() || mob.hurtTime > 0 || mob.getTarget() != null || mob.getLastHurtByMob() != null
            || mob.isPassenger() || mob.isVehicle() || mob.isLeashed() || !mob.getNavigation().isDone() || !mob.getActiveEffects().isEmpty()) {
            return false;
        }
        if (mob instanceof IAnimatedEntity animated && animated.getAnimation() != null && animated.getAnimation() != IAnimatedEntity.NO_ANIMATION) {
            return false;
        }
        final Vec3 motion = mob.getDeltaMovement();
        if (motion.y > 0 || motion.horizontalDistanceSqr() > 1.0E-4) {
            return false;
        }
        for (final Player player : mob.level().players()) {
            if (player.distanceToSqr(mob) < NEAR * NEAR) {
                return false;
            }
        }
        return true;
    }
}
