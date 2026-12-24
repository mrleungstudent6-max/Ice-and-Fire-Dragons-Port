package com.github.alexthe666.iceandfire.entity.props;

import com.github.alexthe666.iceandfire.forge.common.util.LazyOptional;
import net.minecraft.world.entity.Entity;


/** The mod's data of a living entity: a field of the entity (LivingEntityMixin), saved where Forge saves its capabilities. */
public final class EntityDataProvider {
    /** Implemented by every living entity */
    public interface Holder {
        EntityData iceandfire$getEntityData();
    }

    private EntityDataProvider() {
    }

    public static LazyOptional<EntityData> getCapability(final Entity entity) {
        return entity instanceof Holder holder ? LazyOptional.of(holder::iceandfire$getEntityData) : LazyOptional.empty();
    }
}
