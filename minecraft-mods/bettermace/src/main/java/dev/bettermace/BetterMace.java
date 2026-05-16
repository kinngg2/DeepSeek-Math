package dev.bettermace;

import dev.bettermace.config.BetterMaceConfig;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BetterMace implements ModInitializer {
	public static final String MOD_ID = "bettermace";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BetterMaceConfig.load();
		LOGGER.info("[BetterMace] loaded. AOE radius={}, AOE multiplier={}, lightning={}.",
			BetterMaceConfig.get().aoeRadius,
			BetterMaceConfig.get().aoeDamageMultiplier,
			BetterMaceConfig.get().lightningOnCriticalFall);
	}
}
