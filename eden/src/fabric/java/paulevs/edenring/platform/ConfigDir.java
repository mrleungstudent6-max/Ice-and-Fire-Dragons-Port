package paulevs.edenring.platform;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

/** Apart from EdenPlatform: read before any class of the game may load */
public final class ConfigDir {
	private ConfigDir() {}

	public static Path get() {
		return FabricLoader.getInstance().getConfigDir();
	}
}
