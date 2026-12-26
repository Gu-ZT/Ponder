package net.createmod.ponder.enums;

import java.util.function.Consumer;

import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.catnip.client.ConflictSafeKeyMapping;
import net.createmod.catnip.platform.CatnipClientServices;
import net.createmod.ponder.Ponder;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

public enum PonderKeybinds {

	PONDER("ponder", InputConstants.KEY_W);

	private static final class CategoryHolder {
		static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Ponder.asResource("ponder"));
	}

	public static final KeyMapping.Category CATEGORY = CategoryHolder.CATEGORY;

	private final KeyMapping mapping;

	PonderKeybinds(String description, int defaultKey) {
		this.mapping = new ConflictSafeKeyMapping("key.ponder." + description, defaultKey, CategoryHolder.CATEGORY);
	}

	public static void register(Consumer<KeyMapping> registrationCallback) {
		for (PonderKeybinds key : values()) {
			registrationCallback.accept(key.mapping);
		}
	}

	public boolean isDown() {
		return !this.mapping.isUnbound() && CatnipClientServices.CLIENT_HOOKS.isKeyPressed(this.mapping);
	}

	public Component message() {
		return this.mapping.getTranslatedKeyMessage();
	}

}
