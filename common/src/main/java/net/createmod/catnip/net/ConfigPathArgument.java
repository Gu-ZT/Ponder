package net.createmod.catnip.net;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.createmod.catnip.config.ui.ConfigHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ConfigPathArgument implements SerializableArgument.ContextFree<ConfigHelper.ConfigPath> {

	public static final ConfigPathArgument INSTANCE = new ConfigPathArgument();
	public static final SerializableArgument.Type<ConfigPathArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

	public static final SimpleCommandExceptionType PARSE_ERROR
		= new SimpleCommandExceptionType(Component.literal("Unable to parse ConfigPath"));

	public static final List<String> EXAMPLES = List.of("client", "botania:local", "create:client.client.rainbowDebug");
	public static final List<String> BASE_SUGGESTIONS = List.of("client", "local", "synced");

	public static ArgumentType<ConfigHelper.ConfigPath> path() {
		return INSTANCE.toBrigadier();
	}

	public static ConfigHelper.ConfigPath getPath(CommandContext<CommandSourceStack> context, String name) {
		return context.getArgument(name, ConfigHelper.ConfigPath.class);
	}

	@Override
	public SerializableArgument.Type<ConfigPathArgument> type() {
		return TYPE;
	}

	@Override
	public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
		String remaining = builder.getRemaining();
		String[] split = remaining.split(":");

		if (split.length > 1 || remaining.endsWith(":")) {
			List<String> suggestions = new ArrayList<>();
			for (String side : BASE_SUGGESTIONS) {
				suggestions.add(split[0] + ":" + side);
			}
			return suggest(suggestions, builder);
		}

		List<String> matchingMods = new ArrayList<>();
		for (String mod : CatnipServices.PLATFORM.getLoadedMods()) {
			if (mod.startsWith(split[0])) {
				matchingMods.add(mod + ":");
			}
		}

		if (matchingMods.isEmpty()) {
			return suggest(BASE_SUGGESTIONS, builder);
		}

		return suggest(matchingMods, builder);
	}

	private static CompletableFuture<Suggestions> suggest(Iterable<String> candidates, SuggestionsBuilder builder) {
		String lower = builder.getRemaining().toLowerCase(Locale.ROOT);
		for (String candidate : candidates) {
			if (candidate.toLowerCase(Locale.ROOT).startsWith(lower)) {
				builder.suggest(candidate);
			}
		}
		return builder.buildFuture();
	}

	@Override
	public Collection<String> getExamples() {
		return EXAMPLES;
	}

	@Override
	public ConfigHelper.ConfigPath parse(StringReader reader) throws CommandSyntaxException {
		int i = reader.getCursor();

		while (reader.canRead() && Identifier.isAllowedInIdentifier(Character.toLowerCase(reader.peek()))) {
			reader.skip();
		}

		String path = reader.getString().substring(i, reader.getCursor());

		try {
			return ConfigHelper.ConfigPath.parse(path);
		} catch (NullPointerException | IllegalArgumentException e) {
			reader.setCursor(i);
			throw PARSE_ERROR.createWithContext(reader);
		}
	}
}
