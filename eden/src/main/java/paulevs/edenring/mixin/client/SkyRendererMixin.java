package paulevs.edenring.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.world.phys.Vec3;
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
	private void eden_extract(ClientLevel level, float partialTicks, Vec3 camera, SkyRenderState state, CallbackInfo info) {
		EdenSkyRenderer.extract(level, partialTicks);
		if (EdenSkyRenderer.isActive()) state.skyColor = EdenSkyRenderer.getSkyColor(level, partialTicks);
	}

	/** The first of what the vanilla sky is made of; the rest of it is left out */
	@Inject(method = "renderSkyDisc", at = @At("HEAD"), cancellable = true)
	private void eden_render(float red, float green, float blue, CallbackInfo info) {
		if (!EdenSkyRenderer.isActive()) return;
		info.cancel();
		RenderTarget renderTarget = Minecraft.getInstance().getMainRenderTarget();
		EdenSkyRenderer.render(ARGB.colorFromFloat(1.0F, red, green, blue), () -> RenderSystem.getDevice().createCommandEncoder()
			.createRenderPass(() -> "Eden Ring sky", renderTarget.getColorTextureView(), OptionalInt.empty(), renderTarget.getDepthTextureView(), OptionalDouble.empty()));
	}

	@Inject(method = {"renderSunriseAndSunset", "renderSunMoonAndStars", "renderDarkDisc"}, at = @At("HEAD"), cancellable = true)
	private void eden_noVanillaSky(CallbackInfo info) {
		if (EdenSkyRenderer.isActive()) info.cancel();
	}
}
