package com.everbreacks.everadb;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;

/**
 * Registers the root /everadb client command.
 */
public final class EverAdbCommand {
	private EverAdbCommand() {
	}

	/**
	 * Registers /everadb and its subcommands on the client command dispatcher.
	 */
	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(ClientCommands.literal("everadb")
			.executes(ctx -> sendInfo(ctx.getSource()))
			.then(ClientCommands.literal("info")
				.executes(ctx -> sendInfo(ctx.getSource())))
			.then(ClientCommands.literal("help")
				.executes(ctx -> sendHelp(ctx.getSource()))));
	}

	private static int sendInfo(FabricClientCommandSource source) {
		String modVersion = FabricLoader.getInstance()
			.getModContainer(EverAdbClient.MOD_ID)
			.map(c -> c.getMetadata().getVersion().getFriendlyString())
			.orElse("unknown");

		source.sendFeedback(Component.literal("[EverADB] v" + modVersion
			+ " | MC " + SharedConstants.getCurrentVersion().name())
			.withStyle(ChatFormatting.GREEN));
		return Command.SINGLE_SUCCESS;
	}

	private static int sendHelp(FabricClientCommandSource source) {
		source.sendFeedback(Component.literal("[EverADB] /everadb [info|help]")
			.withStyle(ChatFormatting.AQUA));
		return Command.SINGLE_SUCCESS;
	}
}
