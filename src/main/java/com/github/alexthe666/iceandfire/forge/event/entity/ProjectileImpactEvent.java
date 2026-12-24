package com.github.alexthe666.iceandfire.forge.event.entity;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Cancelable;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;

@Cancelable
public class ProjectileImpactEvent extends EntityEvent {
    private final HitResult ray;

    public ProjectileImpactEvent(Projectile projectile, HitResult ray) {
        super(projectile);
        this.ray = ray;
    }

    public HitResult getRayTraceResult() {
        return this.ray;
    }
}
