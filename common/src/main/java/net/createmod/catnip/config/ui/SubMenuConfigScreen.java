package net.createmod.catnip.config.ui;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.screens.Screen;

/**
 * Delegates config subpath opening to {@link BaseConfigScreen} (backed by AnvilLib {@code ConfigScreens}).
 */
public class SubMenuConfigScreen extends BaseConfigScreen {
	public SubMenuConfigScreen(@Nullable Screen parent, String modID) {
		super(parent, modID);
	}

	public static Screen find(ConfigHelper.ConfigPath path) {
		return BaseConfigScreen.forMod(null, path.getModID());
	}
}
