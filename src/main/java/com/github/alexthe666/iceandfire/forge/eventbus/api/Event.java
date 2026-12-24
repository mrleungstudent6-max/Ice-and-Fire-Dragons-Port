package com.github.alexthe666.iceandfire.forge.eventbus.api;

/** The part of Forge's event API the mod uses: an event that can be cancelled if its class says so. */
public class Event {
    private boolean canceled;

    public boolean isCancelable() {
        return this.getClass().isAnnotationPresent(Cancelable.class);
    }

    public boolean isCanceled() {
        return this.canceled;
    }

    public void setCanceled(boolean cancel) {
        if (!this.isCancelable()) {
            throw new UnsupportedOperationException("Attempted to cancel a non-cancelable event " + this.getClass().getName());
        }
        this.canceled = cancel;
    }
}
