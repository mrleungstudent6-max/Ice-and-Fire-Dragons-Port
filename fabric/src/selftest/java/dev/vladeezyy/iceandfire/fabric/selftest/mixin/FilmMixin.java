package dev.vladeezyy.iceandfire.fabric.selftest.mixin;

import dev.vladeezyy.iceandfire.fabric.selftest.Film;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Film: the clock of the game, the camera before each frame and the picture after it */
@Mixin(Minecraft.class)
public class FilmMixin {
	@ModifyArg(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/DeltaTracker$Timer;advanceTime(JZ)I"), index = 0)
	private long film_clock(long time) {
		return Film.clock(time);
	}

	@Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
	private void film_camera(boolean renderLevel, CallbackInfo info) {
		Film.beforeFrame((Minecraft) (Object) this);
	}

	@Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;blitToScreen(II)V"))
	private void film_picture(boolean renderLevel, CallbackInfo info) {
		Film.afterFrame((Minecraft) (Object) this);
	}
}
