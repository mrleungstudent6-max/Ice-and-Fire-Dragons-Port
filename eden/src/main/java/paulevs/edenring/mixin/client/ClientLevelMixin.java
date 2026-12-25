package paulevs.edenring.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import paulevs.edenring.EdenRing;

/** Above the clouds rain does not change the light, only a thunderstorm makes the world a bit darker */
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
	@Inject(method = "getSkyDarken", at = @At("HEAD"), cancellable = true)
	private void eden_getSkyDarken(float timeDelta, CallbackInfoReturnable<Float> info) {
		ClientLevel level = (ClientLevel) (Object) this;
		if (!level.dimension().equals(EdenRing.EDEN_RING_KEY)) return;
		float light = 1.0F - (Mth.cos(level.getTimeOfDay(timeDelta) * Mth.TWO_PI) * 2.0F + 0.2F);
		light = Math.clamp(light, 0.0F, 1.0F);
		light = (1.0F - light) * (1.0F - (level.getThunderLevel(timeDelta) * 5.0F) / 16.0F);
		info.setReturnValue(light * 0.8F + 0.2F);
	}
}
