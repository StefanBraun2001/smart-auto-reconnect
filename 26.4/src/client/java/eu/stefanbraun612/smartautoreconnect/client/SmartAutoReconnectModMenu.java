package eu.stefanbraun612.smartautoreconnect.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import eu.stefanbraun612.smartautoreconnect.client.config.SmartAutoReconnectConfigScreen;
import net.fabricmc.loader.api.FabricLoader;

public class SmartAutoReconnectModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		// Checked before the method reference is created, so the Cloth Config classes are never
		// linked without the mod installed. Without it, edit config/smartautoreconnect.json
		// (tools/config-editor.html in the repo does that in a browser).
		if (!FabricLoader.getInstance().isModLoaded("cloth-config2")) {
			return parent -> null;
		}
		return SmartAutoReconnectConfigScreen::build;
	}
}
