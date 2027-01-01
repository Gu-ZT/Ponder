package net.createmod.ponder;

import java.util.Optional;

import dev.anvilcraft.lib.v2.config.ConfigScreenStyle;
import dev.anvilcraft.lib.v2.config.client.ConfigScreens;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.gui.element.GuiGameElementPipRenderer;
import net.createmod.catnip.gui.element.GuiGameElementRenderState;
import net.createmod.catnip.levelWrappers.WrappedClientLevel;
import net.createmod.catnip.placement.PlacementClient;
import net.createmod.catnip.render.StitchedSprite;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.enums.PonderConfig;
import net.createmod.ponder.enums.PonderKeybinds;
import net.createmod.ponder.foundation.PonderTooltipHandler;
import net.createmod.ponder.foundation.ui.PonderSceneRenderState;
import net.createmod.ponder.foundation.ui.PonderSceneRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

@Mod(value = Ponder.MOD_ID, dist = Dist.CLIENT)
public class NeoForgePonderClient {
	private final ModContainer modContainer;

	public NeoForgePonderClient(IEventBus modEventBus, ModContainer modContainer) {
		this.modContainer = modContainer;

		modEventBus.addListener(NeoForgePonderClient::init);
		modEventBus.addListener(this::loadCompleted);
		modEventBus.addListener(NeoForgePonderClient::registerClientReloadListeners);
		modEventBus.addListener(NeoForgePonderClient::onTextureStitchPost);
		modEventBus.addListener(NeoForgePonderClient::registerKeyMappings);
		modEventBus.addListener(NeoForgePonderClient::registerPictureInPictureRenderers);

		NeoForge.EVENT_BUS.addListener(NeoForgePonderClient::onTickPre);
		NeoForge.EVENT_BUS.addListener(NeoForgePonderClient::onRenderWorld);
		NeoForge.EVENT_BUS.addListener(NeoForgePonderClient::onLoadWorld);
		NeoForge.EVENT_BUS.addListener(NeoForgePonderClient::onUnloadWorld);
		NeoForge.EVENT_BUS.addListener(NeoForgePonderClient::afterRenderOverlayLayer);
		NeoForge.EVENT_BUS.addListener(NeoForgePonderClient::onItemTooltip);
	}

	public static void init(final FMLClientSetupEvent event) {
		PonderClient.init();
	}

	private void loadCompleted(FMLLoadCompleteEvent event) {
		PonderClient.modLoadCompleted();

		ConfigScreens.register(modContainer, spec -> ConfigScreenStyle.SIDEBAR);
		BaseConfigScreen.setDefaultActionFor(Ponder.MOD_ID, base -> base
			.withButtonLabels("Client Settings", null, null)
			.withSpecs(PonderConfig.client().specification, null, null)
		);
	}

	private static void registerClientReloadListeners(AddClientReloadListenersEvent event) {
		event.addListener(Ponder.asResource("client_reload"), PonderClient.RESOURCE_RELOAD_LISTENER);
	}

	private static void onTextureStitchPost(TextureAtlasStitchedEvent event) {
		StitchedSprite.onTextureStitchPost(event.getAtlas());
	}

	private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		event.registerCategory(PonderKeybinds.CATEGORY);
		PonderKeybinds.register(event::register);
	}

	private static void registerPictureInPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
		event.register(PonderSceneRenderState.class, PonderSceneRenderer::new);
		event.register(GuiGameElementRenderState.class, GuiGameElementPipRenderer::new);
	}

	private static void onTickPre(ClientTickEvent.Pre event) {
		PonderClient.onTick();
		PonderTooltipHandler.tick();
	}

	private static void onRenderWorld(SubmitCustomGeometryEvent event) {
		PonderClient.onRenderWorld(
			event.getPoseStack(),
			event.getSubmitNodeCollector(),
			event.getLevelRenderState().cameraRenderState.pos
		);
	}

	private static void onLoadWorld(LevelEvent.Load event) {
		LevelAccessor level = event.getLevel();
		if (!level.isClientSide())
			return;

		if (level instanceof ClientLevel && !(level instanceof WrappedClientLevel)) {
			PonderClient.invalidateRenderers();
			AnimationTickHolder.reset();
		}
	}

	private static void onUnloadWorld(LevelEvent.Unload event) {
		if (!event.getLevel().isClientSide())
			return;

		PonderClient.invalidateRenderers();
		AnimationTickHolder.reset();
	}

	private static void afterRenderOverlayLayer(RenderHudLayerEvent.Post event) {
		if (!VanillaHudLayers.CROSSHAIR.equals(event.getName()))
			return;

		PlacementClient.onRenderCrosshairOverlay(event.getGuiGraphics(), AnimationTickHolder.getPartialTicksUI());
	}

	private static void onItemTooltip(ItemTooltipEvent event) {
		PonderTooltipHandler.addToTooltip(event.getToolTip(), event.getItemStack());
	}
}
