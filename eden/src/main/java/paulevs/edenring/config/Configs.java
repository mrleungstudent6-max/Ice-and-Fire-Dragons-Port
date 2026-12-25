package paulevs.edenring.config;

import paulevs.edenring.EdenRing;

public class Configs {
	public static final EdenPathConfig GENERATOR = new EdenPathConfig(EdenRing.MOD_ID, "generator");

	public static void saveConfigs() {
		GENERATOR.saveChanges();
	}
}
