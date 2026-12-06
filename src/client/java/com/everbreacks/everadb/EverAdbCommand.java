package com.everbreacks.everadb;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

/**
 * Registers the root /everadb client command.
 */
public final class EverAdbCommand {
	private static final SuggestionProvider<FabricClientCommandSource> ONLINE_PLAYERS = (ctx, builder) -> {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		if (connection == null) {
			return builder.buildFuture();
		}
		return SharedSuggestionProvider.suggest(connection.getSuggestionsProvider().getOnlinePlayerNames(), builder);
	};

	private EverAdbCommand() {
	}

	/**
	 * Registers /adb and its subcommands on the client command dispatcher.
	 */
	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(ClientCommands.literal("adb")
			.executes(ctx -> sendInfo(ctx.getSource()))
			.then(ClientCommands.literal("info")
				.executes(ctx -> sendInfo(ctx.getSource())))
			.then(ClientCommands.literal("help")
				.executes(ctx -> sendHelp(ctx.getSource())))
			.then(ClientCommands.literal("tp")
				.then(ClientCommands.argument("player", StringArgumentType.word())
					.suggests(ONLINE_PLAYERS)
					.executes(ctx -> TeleportHelper.tpToPlayer(
						ctx.getSource(),
						StringArgumentType.getString(ctx, "player")))))
			.then(ClientCommands.literal("back")
				.executes(ctx -> TeleportHelper.tpBack(ctx.getSource()))));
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
		source.sendFeedback(Component.literal("[EverADB] /adb [info|help|tp <player>|back]")
			.withStyle(ChatFormatting.AQUA));
		return Command.SINGLE_SUCCESS;
	}
}
