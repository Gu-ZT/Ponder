package net.createmod.catnip.render;

import net.createmod.catnip.gui.UIRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public interface BindableTexture {
	Identifier getLocation();

	default Identifier getId() {
		return getLocation();
	}

	default TextureSetup bind() {
		Identifier loc = getLocation();
		UIRenderHelper.setLastBoundTexture(loc);
		TextureManager manager = Minecraft.getInstance().getTextureManager();
		TextureHandle texture = manager.getTexture(loc);
		return TextureSetup.singleTexture(texture.textureView(), texture.sampler());
	}
}
