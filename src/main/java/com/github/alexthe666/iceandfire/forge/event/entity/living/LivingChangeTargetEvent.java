package com.github.alexthe666.iceandfire.forge.event.entity.living;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Cancelable;
import net.minecraft.world.entity.LivingEntity;

@Cancelable
public class LivingChangeTargetEvent extends LivingEvent {
    private final LivingEntity originalTarget;
    private LivingEntity newTarget;

    public LivingChangeTargetEvent(LivingEntity entity, LivingEntity target) {
        super(entity);
        this.originalTarget = target;
        this.newTarget = target;
    }

    public LivingEntity getOriginalTarget() {
        return this.originalTarget;
    }

    public LivingEntity getNewTarget() {
        return this.newTarget;
    }

    public void setNewTarget(LivingEntity newTarget) {
        this.newTarget = newTarget;
    }
}
