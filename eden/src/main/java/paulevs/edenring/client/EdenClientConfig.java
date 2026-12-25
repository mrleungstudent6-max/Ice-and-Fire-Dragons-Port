package paulevs.edenring.client;

import paulevs.edenring.EdenRing;
import paulevs.edenring.config.EdenPathConfig;

public class EdenClientConfig extends EdenPathConfig {
	private final boolean renderSky;
	private final boolean renderInBuffer;

	public EdenClientConfig() {
		super(EdenRing.MOD_ID, "client");
		renderSky = getBoolean("rendering", "renderSky", true);
		renderInBuffer = getBoolean("rendering", "renderInBuffer", false);
		saveChanges();
	}

	public boolean renderSky() {
		return renderSky;
	}

	public boolean renderInBuffer() {
		return renderInBuffer;
	}
}
