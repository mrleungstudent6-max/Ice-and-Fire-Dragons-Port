package paulevs.edenring.fabric;

import net.fabricmc.api.ClientModInitializer;
import paulevs.edenring.ModParts;
import paulevs.edenring.client.EdenRingClient;

public final class EdenRingFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		if (ModParts.EDEN_RING) EdenRingClient.init();
	}
}
