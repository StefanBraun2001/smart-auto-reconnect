package eu.stefanbraun612.smartautoreconnect.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class SoundUtil {
	// Invalid/unknown sound event IDs simply play nothing rather than erroring.
	public static void play(Minecraft client, String soundId) {
		Identifier id = Identifier.tryParse(soundId);
		if (id == null) {
			return;
		}
		BuiltInRegistries.SOUND_EVENT.get(id).ifPresent(sound ->
				client.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0f, 1.0f)));
	}
}
