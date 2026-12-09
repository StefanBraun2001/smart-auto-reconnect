package eu.stefanbraun612.smartautoreconnect.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Plain Gson load/save for config/smartautoreconnect.json, so the mod never needs Cloth
 * Config just to read its settings. Cloth Config (when installed) only supplies the screen.
 */
public final class ConfigStore {
	private static final Logger LOGGER = LoggerFactory.getLogger("smartautoreconnect");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static SmartAutoReconnectConfig config = new SmartAutoReconnectConfig();

	private ConfigStore() {
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("smartautoreconnect.json");
	}

	public static SmartAutoReconnectConfig get() {
		return config;
	}

	public static void load() {
		Path file = path();
		if (!Files.exists(file)) {
			config = new SmartAutoReconnectConfig();
			save();
			return;
		}
		try {
			SmartAutoReconnectConfig loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), SmartAutoReconnectConfig.class);
			config = loaded != null ? loaded : new SmartAutoReconnectConfig();
			sanitize(config);
			// Rewrite so fields added in newer versions show up in the file for hand-editing.
			save();
		} catch (Exception e) {
			LOGGER.warn("Could not read {} - using defaults. The broken file is kept as .broken until the next save overwrites the original.", file.getFileName(), e);
			try {
				Files.copy(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
			}
			config = new SmartAutoReconnectConfig();
		}
	}

	public static void save() {
		try {
			Files.writeString(path(), GSON.toJson(config), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", path().getFileName(), e);
		}
	}

	// Hand-edited JSON can hold unknown enum names (Gson turns those into null), nulls, or
	// out-of-range numbers - the Cloth screen used to be the only thing enforcing the minimums.
	private static void sanitize(SmartAutoReconnectConfig c) {
		SmartAutoReconnectConfig d = new SmartAutoReconnectConfig();
		if (c.notificationMode == null) c.notificationMode = d.notificationMode;
		if (c.autoStopSound == null) c.autoStopSound = d.autoStopSound;
		c.retryAttempts = Math.max(1, c.retryAttempts);
		c.initialRetryDelaySeconds = Math.max(1, c.initialRetryDelaySeconds);
		c.retryDelayIncrementSeconds = Math.max(0, c.retryDelayIncrementSeconds);
		c.rapidDisconnectLimit = Math.max(1, c.rapidDisconnectLimit);
		c.rapidDisconnectWindowSeconds = Math.max(1, c.rapidDisconnectWindowSeconds);
	}
}
