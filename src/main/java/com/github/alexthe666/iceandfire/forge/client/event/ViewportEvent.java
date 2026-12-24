package com.github.alexthe666.iceandfire.forge.client.event;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Event;
import net.minecraft.client.Camera;

public class ViewportEvent extends Event {
    private final Camera camera;

    private ViewportEvent(Camera camera) {
        this.camera = camera;
    }

    public Camera getCamera() {
        return this.camera;
    }

    public static class ComputeCameraAngles extends ViewportEvent {
        public ComputeCameraAngles(Camera camera) {
            super(camera);
        }
    }
}
