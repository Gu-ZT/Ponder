package net.createmod.catnip.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;

public class ConflictSafeKeyMapping extends KeyMapping {
	public ConflictSafeKeyMapping(String description, int keyCode, KeyMapping.Category category) {
		super(description, InputConstants.Type.KEYBOARD, keyCode, category);
	}

	public ConflictSafeKeyMapping(String description, InputConstants.Type type, int keyCode, KeyMapping.Category category) {
		super(description, type, keyCode, category);
	}

	@Override
	public boolean same(KeyMapping other) {
		if (other instanceof ConflictSafeKeyMapping) {
			return super.same(other);
		}
		return false;
	}
}
