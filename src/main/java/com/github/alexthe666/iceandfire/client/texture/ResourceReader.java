package com.github.alexthe666.iceandfire.client.texture;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.util.Optional;

/** The resource manager of this version throws when there is no such file */
public final class ResourceReader {
    private ResourceReader() {
    }

    public static Optional<Resource> get(ResourceManager manager, ResourceLocation location) {
        try {
            return manager.hasResource(location) ? Optional.of(manager.getResource(location)) : Optional.empty();
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
