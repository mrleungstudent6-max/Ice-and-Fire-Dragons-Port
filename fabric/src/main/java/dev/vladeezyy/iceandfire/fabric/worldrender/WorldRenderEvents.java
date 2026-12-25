package dev.vladeezyy.iceandfire.fabric.worldrender;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.culling.Frustum;

/** The two world render events both mods use. Fabric API has none for 1.21.9: it dropped the old ones there and has the new ones since 1.21.10 */
public final class WorldRenderEvents {
    /** The view of the frame is known, nothing is drawn yet */
    public static final Event<FrustumReady> END_EXTRACTION = EventFactory.createArrayBacked(FrustumReady.class, listeners -> frustum -> {
        for (FrustumReady listener : listeners) listener.accept(frustum);
    });
    /** Right before the entities are submitted: what is submitted here is drawn with them */
    public static final Event<BeforeEntities> BEFORE_ENTITIES = EventFactory.createArrayBacked(BeforeEntities.class, listeners -> context -> {
        for (BeforeEntities listener : listeners) listener.accept(context);
    });

    private WorldRenderEvents() {
    }

    @FunctionalInterface
    public interface FrustumReady {
        void accept(Frustum frustum);
    }

    @FunctionalInterface
    public interface BeforeEntities {
        void accept(WorldRenderContext context);
    }
}
