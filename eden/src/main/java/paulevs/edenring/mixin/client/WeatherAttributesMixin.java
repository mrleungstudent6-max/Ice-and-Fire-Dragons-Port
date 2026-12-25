package paulevs.edenring.mixin.client;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.WeatherAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.client.environment.EdenWeather;

/** Above the clouds rain changes neither the light nor the sky, only a thunderstorm makes the world a bit darker */
@Mixin(WeatherAttributes.class)
public class WeatherAttributesMixin {
	@Inject(method = "addLayer", at = @At("HEAD"), cancellable = true)
	private static void eden_keepSky(EnvironmentAttributeSystem.Builder builder, WeatherAttributes.WeatherAccess access, EnvironmentAttribute<?> attribute, CallbackInfo info) {
		if (access instanceof EdenWeather && attribute == EnvironmentAttributes.SKY_COLOR) info.cancel();
	}

	@ModifyVariable(method = "addLayer", at = @At("HEAD"), argsOnly = true)
	private static WeatherAttributes.WeatherAccess eden_lightAccess(WeatherAttributes.WeatherAccess access, EnvironmentAttributeSystem.Builder builder, WeatherAttributes.WeatherAccess same, EnvironmentAttribute<?> attribute) {
		if (!(access instanceof EdenWeather weather)) return access;
		return attribute == EnvironmentAttributes.SKY_LIGHT_FACTOR || attribute == EnvironmentAttributes.SKY_LIGHT_COLOR ? weather.onlyThunder() : access;
	}
}
