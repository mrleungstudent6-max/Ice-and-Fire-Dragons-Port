package paulevs.edenring.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.EdenRing;

/** No haze in the Eden Ring: only the fog at the edge of the view distance, as in the versions before the environment attributes */
@Mixin(AtmosphericFogEnvironment.class)
public class AtmosphericFogEnvironmentMixin {
	@Inject(method = "setupFog", at = @At("TAIL"))
	private void eden_setupFog(FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker deltaTracker, CallbackInfo info) {
		if (!level.dimension().equals(EdenRing.EDEN_RING_KEY) || Minecraft.getInstance().gui.hud.getBossOverlay().shouldCreateWorldFog()) return;
		fog.environmentalStart = 1.0E6F;
		fog.environmentalEnd = 2.0E6F;
	}
}
