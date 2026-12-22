package com.github.alexthe666.iceandfire.forge.event.entity.living;

import net.minecraft.world.entity.Mob;

public class MobSpawnEvent extends LivingEvent {
    private final Mob mob;

    public MobSpawnEvent(Mob mob) {
        super(mob);
        this.mob = mob;
    }

    @Override
    public Mob getEntity() {
        return this.mob;
    }

    public static class FinalizeSpawn extends MobSpawnEvent {
        public FinalizeSpawn(Mob mob) {
            super(mob);
        }
    }
}
