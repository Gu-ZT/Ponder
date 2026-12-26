package net.createmod.catnip.gui.element;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class StencilElement extends AbstractRenderElement {
	@Override
	public void render(GuiGraphicsExtractor graphics) {
		graphics.pose().pushMatrix();
		transform(graphics);
		prepareStencil(graphics);
		renderStencil(graphics);
		prepareElement(graphics);
		renderElement(graphics);
		cleanUp(graphics);
		graphics.pose().popMatrix();
	}

	protected abstract void renderStencil(GuiGraphicsExtractor graphics);

	protected abstract void renderElement(GuiGraphicsExtractor graphics);

	protected void transform(GuiGraphicsExtractor graphics) {
		graphics.pose().translate(x, y);
	}

	protected void prepareStencil(GuiGraphicsExtractor graphics) {
		// No raw GL stencil calls in MC 26.4.1 (Vulkan/OpenGL dual-backend safe)
	}

	protected void prepareElement(GuiGraphicsExtractor graphics) {
	}

	protected void cleanUp(GuiGraphicsExtractor graphics) {
	}
}
