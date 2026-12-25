package paulevs.edenring.mixin.common;

import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.allay.Allay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.EdenRing;
import paulevs.edenring.world.EdenTime;

/** Allays of the Eden Ring are vexes at night */
@Mixin(Allay.class)
public abstract class AllayMixin {
	@Inject(method = "tick()V", at = @At("TAIL"))
	private void eden_considerConvertingToVex(CallbackInfo ci) {
		Allay self = (Allay) (Object) this;
		if (!self.level().isClientSide() && !self.isRemoved() && self.level().dimension() == EdenRing.EDEN_RING_KEY && EdenTime.isNight(self.level())) {
			self.convertTo(EntityTypes.VEX, ConversionParams.single(self, true, true), vex -> {});
		}
	}
}
