package paulevs.edenring.mixin.client;

import net.minecraft.client.renderer.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import paulevs.edenring.client.environment.EdenFog;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
	@Inject(method = "computeFogColor", at = @At("RETURN"))
	private static void eden_color(CallbackInfoReturnable<Vector4f> info) {
		EdenFog.color = info.getReturnValue();
	}
}
