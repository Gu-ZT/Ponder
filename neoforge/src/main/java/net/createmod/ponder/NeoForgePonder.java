package net.createmod.ponder;

import java.util.Map;
import java.util.Set;

import net.createmod.catnip.command.CatnipCommands;
import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.net.CatnipPackets;
import net.createmod.catnip.net.ConfigPathArgument;
import net.createmod.ponder.command.PonderCommands;
import net.createmod.ponder.enums.PonderConfig;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Ponder.MOD_ID)
public class NeoForgePonder {

	private static final DeferredRegister<SerializableArgument.Type<?>> COMMAND_ARGUMENT_TYPES = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, Ponder.MOD_ID);

	private static final DeferredHolder<SerializableArgument.Type<?>, SerializableArgument.Type<ConfigPathArgument>> CONFIG_PATH_ARGUMENT_TYPE =
		COMMAND_ARGUMENT_TYPES.register("config_path", () -> ConfigPathArgument.TYPE);

	public NeoForgePonder(IEventBus modEventBus, ModContainer modContainer) {
		modEventBus.addListener(NeoForgePonder::init);
		modEventBus.addListener(NeoForgePonder::onConfigLoad);
		modEventBus.addListener(NeoForgePonder::onConfigReload);

		COMMAND_ARGUMENT_TYPES.register(modEventBus);

		registerConfigs(modContainer);
		CatnipPackets.register();

		NeoForge.EVENT_BUS.addListener(NeoForgePonder::registerCommands);
	}

	public static void init(final FMLCommonSetupEvent event) {
		Ponder.init();
	}

	private static void registerConfigs(ModContainer modContainer) {
		Set<Map.Entry<ModConfig.Type, ConfigBase>> entries = PonderConfig.registerConfigs();
		for (Map.Entry<ModConfig.Type, ConfigBase> entry : entries) {
			modContainer.registerConfig(entry.getKey(), entry.getValue().specification);
		}
	}

	private static void registerCommands(RegisterCommandsEvent event) {
		PonderCommands.register(event.getDispatcher());
		CatnipCommands.register(event.getDispatcher());
	}

	private static void onConfigLoad(ModConfigEvent.Loading event) {
		PonderConfig.onLoad(event.getConfig());
	}

	private static void onConfigReload(ModConfigEvent.Reloading event) {
		PonderConfig.onReload(event.getConfig());
	}
}
