package com.everbreacks.everadb;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Handles /adb tp and /adb back with per-world saved coordinates.
 */
public final class TeleportHelper {
	private record SavedPos(double x, double y, double z) {
	}

	private static final Map<String, SavedPos> LAST_POS_BY_WORLD = new HashMap<>();

	private TeleportHelper() {
	}

	/**
	 * Saves current coordinates for the current world and sends /tp &lt;target&gt;.
	 */
	public static int tpToPlayer(FabricClientCommandSource source, String target) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		ClientLevel level = client.level;
		ClientPacketListener connection = client.getConnection();

		if (player == null || level == null || connection == null) {
			return 0;
		}

		String worldKey = level.dimension().toString();
		LAST_POS_BY_WORLD.put(worldKey, new SavedPos(player.getX(), player.getY(), player.getZ()));

		connection.sendCommand("tp " + target);
		source.sendFeedback(Component.literal("[EverADB] Saved pos, teleporting to " + target)
			.withStyle(ChatFormatting.GREEN));
		return Command.SINGLE_SUCCESS;
	}

	/**
	 * Teleports back to the last saved coordinates in the current world.
	 */
	public static int tpBack(FabricClientCommandSource source) {
		Minecraft client = Minecraft.getInstance();
		ClientLevel level = client.level;
		ClientPacketListener connection = client.getConnection();

		if (level == null || connection == null) {
			return 0;
		}

		String worldKey = level.dimension().toString();
		SavedPos saved = LAST_POS_BY_WORLD.get(worldKey);
		if (saved == null) {
			source.sendFeedback(Component.literal("[EverADB] No saved position in this world")
				.withStyle(ChatFormatting.RED));
			return 0;
		}

		String coords = String.format(Locale.ROOT, "%.2f %.2f %.2f", saved.x(), saved.y(), saved.z());
		connection.sendCommand("tp " + coords);
		source.sendFeedback(Component.literal("[EverADB] Returning to " + coords)
			.withStyle(ChatFormatting.GREEN));
		return Command.SINGLE_SUCCESS;
	}

	/**
	 * Clears all saved coordinates (e.g. on server disconnect).
	 */
	public static void clear() {
		LAST_POS_BY_WORLD.clear();
	}
}
