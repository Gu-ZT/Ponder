package net.createmod.ponder.command;

import java.util.Collection;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;

import net.createmod.catnip.net.packets.ClientboundSimpleActionPacket;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public class PonderCommand {
	//public static final SuggestionProvider<CommandSourceStack> ITEM_PONDERS = SuggestionProviders.register(Identifier.withDefaultNamespace("all_ponders"), (iSuggestionProviderCommandContext, builder) -> SharedSuggestionProvider.suggestResource(PonderRegistry.ALL.keySet().stream(), builder));
	//TODO PonderRegistry can't be loaded on Server Dist

	static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("ponder")
			.executes(ctx -> openScene("ponder:tags", ctx.getSource().getPlayerOrException()))
			.then(Commands.literal("reload")
				.executes(ctx -> reloadPonderIndex(ctx.getSource().getPlayerOrException()))
			)
			.then(Commands.literal("index")
				.executes(ctx -> openScene("ponder:index", ctx.getSource().getPlayerOrException()))
			)
			.then(Commands.literal("tags")
				.executes(ctx -> openScene("ponder:tags", ctx.getSource().getPlayerOrException()))
			)
			.then(Commands.argument("scene", IdentifierArgument.id())
				//.suggests(ITEM_PONDERS)
				.executes(ctx -> openScene(IdentifierArgument.getId(ctx, "scene").toString(),
					ctx.getSource().getPlayerOrException()))
				.then(Commands.argument("targets", EntityArgument.players())
					.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
					.executes(ctx -> openScene(
						IdentifierArgument.getId(ctx, "scene").toString(),
						EntityArgument.getPlayers(ctx, "targets")))
				)
			);

	}

	private static int openScene(String sceneId, ServerPlayer player) {
		return openScene(sceneId, ImmutableList.of(player));
	}

	private static int openScene(String sceneId, Collection<? extends ServerPlayer> players) {
		for (ServerPlayer player : players) {
			if (CatnipServices.HOOKS.isPlayerFake(player))
				continue;

			CatnipServices.NETWORK.sendToClient(
				player,
				new ClientboundSimpleActionPacket("openPonder", sceneId)
			);
		}
		return Command.SINGLE_SUCCESS;
	}

	private static int reloadPonderIndex(ServerPlayer player) {
		CatnipServices.NETWORK.simpleActionToClient(player, "reloadPonder", "");

		return Command.SINGLE_SUCCESS;
	}
}
