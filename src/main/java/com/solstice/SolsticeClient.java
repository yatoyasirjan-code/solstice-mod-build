package com.solstice;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SolsticeClient implements ModInitializer {
	public static final String MOD_ID = "solstice-client";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Solstice Client initialized.");
	}
}

