package paulevs.edenring.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.client.environment.renderers.EdenSkyRenderer;

import java.util.OptionalDouble;
import java.util.OptionalInt;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void eden_extract(ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo info) {
		EdenSkyRenderer.extract(level, partialTicks);
	}

	/** The first of what the vanilla sky is made of; the rest of it is left out */
	@Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
	private void eden_render(int skyColor, CallbackInfo info) {
		if (!EdenSkyRenderer.isActive()) return;
		info.cancel();
		RenderTarget renderTarget = Minecraft.getInstance().getMainRenderTarget();
		try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
				.createRenderPass(() -> "Eden Ring sky", renderTarget.getColorTextureView(), OptionalInt.empty(), renderTarget.getDepthTextureView(), OptionalDouble.empty())) {
			EdenSkyRenderer.render(skyColor, pass);
		}
	}

	@Inject(method = {"renderSunriseAndSunset", "renderSunMoonAndStars", "renderDarkDisc"}, at = @At("HEAD"), cancellable = true)
	private void eden_noVanillaSky(CallbackInfo info) {
		if (EdenSkyRenderer.isActive()) info.cancel();
	}
}
