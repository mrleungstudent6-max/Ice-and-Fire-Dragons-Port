package paulevs.edenring.mixin.client;

import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.client.environment.renderers.EdenSkyRenderer;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void eden_extract(ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo info) {
		EdenSkyRenderer.extract(level, partialTicks);
	}

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void eden_render(SkyRenderState state, RenderPass renderPass, Vector4f fogColor, CallbackInfo info) {
		if (!EdenSkyRenderer.isActive()) return;
		EdenSkyRenderer.render(state, renderPass);
		info.cancel();
	}
}
