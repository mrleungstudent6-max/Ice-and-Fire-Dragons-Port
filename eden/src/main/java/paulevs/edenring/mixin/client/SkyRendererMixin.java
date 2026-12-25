package paulevs.edenring.mixin.client;

import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.client.environment.renderers.EdenSkyRenderer;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	/** The first of what the vanilla sky is made of; the rest of it is left out */
	@Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
	private void eden_render(float red, float green, float blue, CallbackInfo info) {
		if (!EdenSkyRenderer.isActive()) return;
		info.cancel();
		EdenSkyRenderer.render();
	}

	@Inject(method = {"renderSunriseAndSunset", "renderSunMoonAndStars", "renderDarkDisc"}, at = @At("HEAD"), cancellable = true)
	private void eden_noVanillaSky(CallbackInfo info) {
		if (EdenSkyRenderer.isActive()) info.cancel();
	}
}
