package com.solstice;

import net.fabricmc.api.ClientModInitializer;

public class SolsticeClientClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SolsticeClient.LOGGER.info("Solstice Client client initialized.");
	}
}

