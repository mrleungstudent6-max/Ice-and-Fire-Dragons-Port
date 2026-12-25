package paulevs.edenring;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Which of the two mods in this jar are played: "content" in config/iceandfire-common.toml. Read when the game starts, before
 * the mixins apply (so no Minecraft class here); a change needs a restart, and the server and its players need the same choice.
 */
public final class ModParts {
	public static final String ICE_AND_FIRE_ONLY = "ice_and_fire";
	public static final String EDEN_RING_ONLY = "eden_ring";
	public static final String BOTH = "both";

	public static final String CONTENT;
	public static final boolean ICE_AND_FIRE;
	public static final boolean EDEN_RING;

	private static final String FILE = "iceandfire-common.toml";
	private static final Pattern LINE = Pattern.compile("(?m)^[ \\t]*content[ \\t]*=[ \\t]*\"?([A-Za-z_]+)\"?");

	static {
		Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE);
		String content = ICE_AND_FIRE_ONLY;
		try {
			if (Files.exists(file)) {
				Matcher matcher = LINE.matcher(Files.readString(file));
				if (matcher.find()) {
					String value = matcher.group(1).toLowerCase(java.util.Locale.ROOT);
					if (value.equals(EDEN_RING_ONLY) || value.equals(BOTH) || value.equals(ICE_AND_FIRE_ONLY)) content = value;
					else System.err.println("[Ice and Fire] Unknown content \"" + value + "\" in config/" + FILE + ", using \"" + content + "\"");
				}
			}
		}
		catch (Exception e) {
			System.err.println("[Ice and Fire] Could not read config/" + FILE + ", using \"" + content + "\": " + e);
		}
		CONTENT = content;
		ICE_AND_FIRE = !content.equals(EDEN_RING_ONLY);
		EDEN_RING = !content.equals(ICE_AND_FIRE_ONLY);
	}

	private ModParts() {}

	/** For the config spec */
	public static boolean isContent(Object value) {
		return value instanceof String text && (text.equalsIgnoreCase(ICE_AND_FIRE_ONLY) || text.equalsIgnoreCase(EDEN_RING_ONLY) || text.equalsIgnoreCase(BOTH));
	}

	/** The comment of the option in iceandfire-common.toml */
	public static String[] configLines() {
		return new String[] {
			"What to play (restart the game after a change):",
			"  \"ice_and_fire\" = only Ice and Fire (default)",
			"  \"eden_ring\"    = only Eden Ring",
			"  \"both\"         = both mods",
			"A server and its players need the same choice. Switching a mod off removes its blocks, items, mobs and dimension from",
			"worlds that have them: back the world up first."
		};
	}
}
