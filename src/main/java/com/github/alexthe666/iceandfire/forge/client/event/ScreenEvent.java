package com.github.alexthe666.iceandfire.forge.client.event;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Cancelable;
import com.github.alexthe666.iceandfire.forge.eventbus.api.Event;
import net.minecraft.client.gui.screens.Screen;

public class ScreenEvent extends Event {
    private final Screen screen;

    private ScreenEvent(Screen screen) {
        this.screen = screen;
    }

    public Screen getScreen() {
        return this.screen;
    }

    @Cancelable
    public static class Opening extends ScreenEvent {
        private Screen newScreen;

        public Opening(Screen screen) {
            super(screen);
            this.newScreen = screen;
        }

        public Screen getNewScreen() {
            return this.newScreen;
        }

        public void setNewScreen(Screen newScreen) {
            this.newScreen = newScreen;
        }
    }
}
