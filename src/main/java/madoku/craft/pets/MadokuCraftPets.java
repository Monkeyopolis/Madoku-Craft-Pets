package madoku.craft.pets;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MadokuCraftPets implements ModInitializer {
	public static final String MOD_ID = "madoku-craft-pets";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Madoku Craft Pets initialized.");
	}
}
