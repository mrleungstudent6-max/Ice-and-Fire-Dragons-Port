package paulevs.edenring.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.fabricmc.loader.api.FabricLoader;
import paulevs.edenring.EdenRing;

import java.nio.file.Files;
import java.nio.file.Path;

/** A JSON file in config/edenring (the original used BCLib's config classes); missing entries get their default */
public class EdenPathConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private final Path file;
	private JsonObject root = new JsonObject();
	private boolean changed;

	public EdenPathConfig(String modID, String group) {
		file = FabricLoader.getInstance().getConfigDir().resolve(modID).resolve(group + ".json");
		if (Files.exists(file)) {
			try {
				JsonObject read = GSON.fromJson(Files.readString(file), JsonObject.class);
				if (read != null) root = read;
			}
			catch (Exception e) {
				EdenRing.LOGGER.error("Could not read {}, using the defaults", file, e);
			}
		}
	}

	private JsonElement get(String path, String entry, JsonPrimitive def) {
		JsonObject section = root;
		if (path != null && !path.isEmpty()) {
			for (String part : path.split("\\.")) {
				if (!(section.get(part) instanceof JsonObject)) {
					section.add(part, new JsonObject());
					changed = true;
				}
				section = section.getAsJsonObject(part);
			}
		}
		JsonElement value = section.get(entry);
		boolean valid = value instanceof JsonPrimitive primitive && primitive.isBoolean() == def.isBoolean() && primitive.isNumber() == def.isNumber();
		if (!valid) {
			section.add(entry, def);
			changed = true;
			return def;
		}
		return value;
	}

	public float getFloat(String path, String entry, float def) {
		return get(path, entry, new JsonPrimitive(def)).getAsFloat();
	}

	public int getInt(String path, String entry, int def) {
		return get(path, entry, new JsonPrimitive(def)).getAsInt();
	}

	public boolean getBoolean(String path, String entry, boolean def) {
		return get(path, entry, new JsonPrimitive(def)).getAsBoolean();
	}

	public void saveChanges() {
		if (!changed) return;
		changed = false;
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, GSON.toJson(root));
		}
		catch (Exception e) {
			EdenRing.LOGGER.error("Could not write {}", file, e);
		}
	}
}
