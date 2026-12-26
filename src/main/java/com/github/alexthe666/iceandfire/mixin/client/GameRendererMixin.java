package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.client.IafClientSetup;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "reloadShaders", at = @At("RETURN"))
    private void iceandfire$loadShaders(ResourceManager resources, CallbackInfo ci) {
        IafClientSetup.loadShaders(resources);
    }
}
