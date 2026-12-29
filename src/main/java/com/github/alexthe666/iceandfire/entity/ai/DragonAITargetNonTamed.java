package com.github.alexthe666.iceandfire.entity.ai;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.function.Predicate;

public class DragonAITargetNonTamed<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    private final EntityDragonBase dragon;
    /** Config (limitWildDragonSearchHeight): mobs are searched this far above and below the dragon, players as far as ever */
    private static final double MOB_VERTICAL_REACH = 32.0D;
    private boolean limited;

    public DragonAITargetNonTamed(EntityDragonBase entityIn, Class<T> classTarget, boolean checkSight, Predicate<LivingEntity> targetSelector) {
        super(entityIn, classTarget, 5, checkSight, false, targetSelector);
        this.setFlags(EnumSet.of(Flag.TARGET));
        this.dragon = entityIn;
    }

    @Override
    public boolean canUse() {
        if (dragon.isTame()) {
            return false;
        }

        if (dragon.lookingForRoostAIFlag) {
            return false;
        }

        boolean canUse = super.canUse();
        boolean isSleeping = dragon.isSleeping();

        if (canUse) {
            if (isSleeping && target instanceof Player) {
                return dragon.distanceToSqr(target) <= 16;
            }

            return !isSleeping;
        }

        return false;
    }

    @Override
    protected void findTarget() {
        this.limited = com.github.alexthe666.iceandfire.IafConfig.limitWildDragonSearchHeight;
        try {
            super.findTarget();
        } finally {
            this.limited = false;
        }
        if (!com.github.alexthe666.iceandfire.IafConfig.limitWildDragonSearchHeight) {
            return;
        }
        // a player who flies high above a roost is still seen: read from the short list of players
        AABB full = this.getTargetSearchArea(this.getFollowDistance());
        double nearest = this.target == null ? Double.MAX_VALUE : this.target.distanceToSqr(this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
        for (Player player : this.mob.level().players()) {
            double distance = player.distanceToSqr(this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
            if (distance < nearest && this.targetType.isInstance(player) && player.getBoundingBox().intersects(full) && this.targetConditions.test(this.mob, player)) {
                nearest = distance;
                this.target = player;
            }
        }
    }

    @Override
    protected @NotNull AABB getTargetSearchArea(double targetDistance) {
        if (this.limited) {
            AABB box = this.dragon.getBoundingBox();
            if (this.dragon.isSleeping() && com.github.alexthe666.iceandfire.IafConfig.farCreaturesRest) {
                // asleep only a player within 4 blocks wakes it, and only if nothing is nearer to its eyes: all of that is in this box
                double reach = 4.0D + Math.abs(this.dragon.getEyeHeight());
                return box.inflate(reach);
            }
            double up = Math.min(targetDistance, MOB_VERTICAL_REACH);
            double down = up;
            if (this.dragon.isFlying() || this.dragon.isHovering()) {
                // in the air down to 32 blocks below the ground under it
                int ground = this.mob.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.dragon.getBlockX(), this.dragon.getBlockZ());
                down = Math.min(targetDistance, Math.max(down, box.minY - ground + MOB_VERTICAL_REACH));
            }
            return new AABB(box.minX - targetDistance, box.minY - down, box.minZ - targetDistance, box.maxX + targetDistance, box.maxY + up, box.maxZ + targetDistance);
        }
        return this.dragon.getBoundingBox().inflate(targetDistance, targetDistance, targetDistance);
    }

    @Override
    protected double getFollowDistance() {
        AttributeInstance iattributeinstance = this.mob.getAttribute(Attributes.FOLLOW_RANGE);
        return iattributeinstance == null ? 128.0D : iattributeinstance.getValue();
    }
}