package com.everbreacks.everadb;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint for the EverADB mod.
 */
public final class EverAdbClient implements ClientModInitializer {
	public static final String MOD_ID = "everadb";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			EverAdbCommand.register(dispatcher)
		);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TeleportHelper.clear());
		LOGGER.info("EverADB initialized");
	}
}
