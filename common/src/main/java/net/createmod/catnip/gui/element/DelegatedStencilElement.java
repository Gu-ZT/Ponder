package net.createmod.catnip.gui.element;

import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class DelegatedStencilElement extends StencilElement {
	protected static final FadableScreenElement EMPTY_RENDERER = (graphics, width, height, alpha) -> {};
	protected static final FadableScreenElement DEFAULT_ELEMENT = (graphics, width, height, alpha) ->
		UIRenderHelper.angledGradient(
			graphics, 0, -3, 5, height + 4, width + 6,
			new Color(0xff_10dd10).scaleAlpha(alpha),
			new Color(0xff_1010dd).scaleAlpha(alpha)
		);

	protected FadableScreenElement stencil;
	protected FadableScreenElement element;

	public DelegatedStencilElement() {
		stencil = EMPTY_RENDERER;
		element = DEFAULT_ELEMENT;
	}

	public DelegatedStencilElement(FadableScreenElement stencil, FadableScreenElement element) {
		this.stencil = stencil;
		this.element = element;
	}

	@SuppressWarnings("unchecked")
	public <T extends DelegatedStencilElement> T withStencilRenderer(FadableScreenElement renderer) {
		stencil = renderer;
		return (T) this;
	}

	@SuppressWarnings("unchecked")
	public <T extends DelegatedStencilElement> T withElementRenderer(FadableScreenElement renderer) {
		element = renderer;
		return (T) this;
	}

	@Override
	protected void renderStencil(GuiGraphicsExtractor graphics) {
		stencil.render(graphics, width, height, 1);
	}

	@Override
	protected void renderElement(GuiGraphicsExtractor graphics) {
		element.render(graphics, width, height, alpha);
	}
}
