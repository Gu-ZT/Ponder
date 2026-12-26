package net.createmod.catnip.gui.element;

import net.minecraft.client.gui.GuiGraphicsExtractor;

@FunctionalInterface
public interface FadableScreenElement {
	void render(GuiGraphicsExtractor graphics, int x, int y, float alpha);
}
