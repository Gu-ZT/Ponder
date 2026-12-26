package net.createmod.catnip.config.ui;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.gui.modlist.ModListScreen;

public class ConfigModListScreen extends ConfigScreen {
	public ConfigModListScreen(@Nullable Screen parent) {
		super(parent);
	}

	@Override
	protected void init() {
		super.init();
		if (minecraft != null) {
			minecraft.gui.setScreen(ModListScreen.create(parent));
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
		graphics.centeredText(font, Component.literal("Mod Configurations"), width / 2, height / 2 - 20, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		if (minecraft != null) {
			minecraft.gui.setScreen(parent);
		}
	}
}
