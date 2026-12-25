package paulevs.edenring.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.client.environment.renderers.EdenSkyRenderer;

import java.util.OptionalDouble;
import java.util.OptionalInt;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	/** The first of what the vanilla sky is made of; the rest of it is left out */
	@Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
	private void eden_render(float red, float green, float blue, CallbackInfo info) {
		Minecraft minecraft = Minecraft.getInstance();
		float partialTicks = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		EdenSkyRenderer.extract(minecraft.level, partialTicks);
		if (!EdenSkyRenderer.isActive()) return;
		info.cancel();
		RenderTarget renderTarget = minecraft.getMainRenderTarget();
		EdenSkyRenderer.render(EdenSkyRenderer.getSkyColor(minecraft.level, partialTicks), () -> RenderSystem.getDevice().createCommandEncoder()
			.createRenderPass(() -> "Eden Ring sky", renderTarget.getColorTextureView(), OptionalInt.empty(), renderTarget.getDepthTextureView(), OptionalDouble.empty()));
	}

	@Inject(method = {"renderSunriseAndSunset", "renderSunMoonAndStars", "renderDarkDisc"}, at = @At("HEAD"), cancellable = true)
	private void eden_noVanillaSky(CallbackInfo info) {
		if (EdenSkyRenderer.isActive()) info.cancel();
	}
}
