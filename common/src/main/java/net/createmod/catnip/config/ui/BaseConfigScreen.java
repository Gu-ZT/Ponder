package net.createmod.catnip.config.ui;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;

import org.jspecify.annotations.Nullable;

import dev.anvilcraft.lib.v2.config.ConfigScreenStyle;
import dev.anvilcraft.lib.v2.config.client.ConfigScreens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Compatibility facade over AnvilLib's {@link ConfigScreens} ({@link ConfigScreenStyle#SIDEBAR}).
 */
public class BaseConfigScreen extends ConfigScreen {
	private static final Map<String, UnaryOperator<BaseConfigScreen>> defaultActions = new HashMap<>();

	protected final String modID;
	@Nullable
	protected ModConfigSpec clientSpec;
	@Nullable
	protected ModConfigSpec commonSpec;
	@Nullable
	protected ModConfigSpec serverSpec;
	@Nullable
	protected String clientTitle = "Client Settings";
	@Nullable
	protected String commonTitle = "Common Settings";
	@Nullable
	protected String serverTitle = "Server Settings";

	public BaseConfigScreen(@Nullable Screen parent, String modID) {
		super(parent);
		this.modID = modID;
		ConfigScreen.modID = modID;
		UnaryOperator<BaseConfigScreen> action = defaultActions.get(modID);
		if (action != null) {
			action.apply(this);
		}
	}

	public static void setDefaultActionFor(String modID, UnaryOperator<BaseConfigScreen> transform) {
		defaultActions.put(modID, transform);
	}

	public static Screen forMod(@Nullable Screen parent, String modID) {
		Optional<? extends ModContainer> container = ModList.get().getModContainerById(modID);
		if (container.isPresent()) {
			return ConfigScreens.create(container.get(), parent, spec -> ConfigScreenStyle.SIDEBAR);
		}
		return new BaseConfigScreen(parent, modID);
	}

	public BaseConfigScreen withSpecs(
		@Nullable ModConfigSpec client,
		@Nullable ModConfigSpec common,
		@Nullable ModConfigSpec server
	) {
		this.clientSpec = client;
		this.commonSpec = common;
		this.serverSpec = server;
		return this;
	}

	public BaseConfigScreen withButtonLabels(@Nullable String client, @Nullable String common, @Nullable String server) {
		this.clientTitle = client;
		this.commonTitle = common;
		this.serverTitle = server;
		return this;
	}

	public BaseConfigScreen withTitles(@Nullable String client, @Nullable String common, @Nullable String server) {
		return withButtonLabels(client, common, server);
	}

	@Override
	protected void init() {
		super.init();
		Minecraft mc = Minecraft.getInstance();
		Optional<? extends ModContainer> container = ModList.get().getModContainerById(modID);
		if (container.isPresent()) {
			Screen anvillibScreen = ConfigScreens.create(container.get(), parent, spec -> ConfigScreenStyle.SIDEBAR);
			mc.gui.setScreen(anvillibScreen);
			return;
		}
		addRenderableWidget(
			Button.builder(CommonComponents.GUI_DONE, b -> onClose())
				.bounds(width / 2 - 100, height / 2 + 20, 200, 20)
				.build()
		);
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		graphics.centeredText(font, Component.literal(modID + " Configuration"), width / 2, height / 2 - 20, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		if (minecraft != null) {
			minecraft.gui.setScreen(parent);
		}
	}
}
