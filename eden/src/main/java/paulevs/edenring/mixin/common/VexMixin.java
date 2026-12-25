package paulevs.edenring.mixin.common;

import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Vex;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.EdenRing;
import paulevs.edenring.world.EdenTime;

/** Vexes of the Eden Ring are allays by day */
@Mixin(Vex.class)
public abstract class VexMixin {
	@Shadow
	private boolean hasLimitedLife;
	@Shadow
	private int limitedLifeTicks;

	@Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
	private void eden_considerConvertingToAllay(CallbackInfo ci) {
		Vex self = (Vex) (Object) this;
		if (self.level().dimension() != EdenRing.EDEN_RING_KEY) return;
		if (hasLimitedLife && limitedLifeTicks < 20) limitedLifeTicks = 20;
		if (!self.level().isClientSide() && !self.isRemoved() && !EdenTime.isNight(self.level())
				&& self.convertTo(EntityTypes.ALLAY, ConversionParams.single(self, true, true), allay -> {}) != null) {
			ci.cancel();
		}
	}
}
