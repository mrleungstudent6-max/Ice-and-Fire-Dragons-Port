package paulevs.edenring.mixin.client;

import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.WeatherAttributes;
import net.minecraft.world.level.Level;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.environment.EdenWeather;

@Mixin(EnvironmentAttributeSystem.class)
public class EnvironmentAttributeSystemMixin {
	@ModifyExpressionValue(method = "addDefaultLayers", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/WeatherAttributes$WeatherAccess;from(Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/attribute/WeatherAttributes$WeatherAccess;"))
	private static WeatherAttributes.WeatherAccess eden_weather(WeatherAttributes.WeatherAccess access, @Local(argsOnly = true) Level level) {
		return level.isClientSide() && level.dimension().equals(EdenRing.EDEN_RING_KEY) ? new EdenWeather(access) : access;
	}
}
