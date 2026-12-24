package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.forge.client.event.ViewportEvent;
import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ViewportEvent.ComputeCameraAngles */
@Mixin(GameRenderer.class)
public abstract class CameraSetupMixin {
    @Shadow
    @Final
    private Camera mainCamera;

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V", shift = At.Shift.AFTER))
    private void iceandfire$cameraSetup(CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new ViewportEvent.ComputeCameraAngles(this.mainCamera));
    }
}
