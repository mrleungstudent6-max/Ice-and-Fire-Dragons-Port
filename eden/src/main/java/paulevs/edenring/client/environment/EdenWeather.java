package paulevs.edenring.client.environment;

import net.minecraft.world.attribute.WeatherAttributes;

/** The weather as the client sees it in the Eden Ring */
public record EdenWeather(WeatherAttributes.WeatherAccess weather) implements WeatherAttributes.WeatherAccess {
	@Override
	public float rainLevel() {
		return weather.rainLevel();
	}

	@Override
	public float thunderLevel() {
		return weather.thunderLevel();
	}

	/** Takes thunder for rain, which darkens the world by 5/16, and ignores rain */
	public WeatherAttributes.WeatherAccess onlyThunder() {
		return new WeatherAttributes.WeatherAccess() {
			@Override
			public float rainLevel() {
				return weather.thunderLevel();
			}

			@Override
			public float thunderLevel() {
				return 0.0F;
			}
		};
	}
}
