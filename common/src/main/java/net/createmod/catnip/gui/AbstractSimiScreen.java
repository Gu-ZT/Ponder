package net.createmod.catnip.gui;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public abstract class AbstractSimiScreen extends Screen {
	protected static final Color BACKGROUND_COLOR = new Color(0x50_101010, true);

	protected int windowWidth, windowHeight;
	protected int windowXOffset, windowYOffset;
	protected int guiLeft, guiTop;

	protected AbstractSimiScreen(Component title) {
		super(title);
	}

	protected AbstractSimiScreen() {
		this(CommonComponents.EMPTY);
	}

	protected void setWindowSize(int width, int height) {
		windowWidth = width;
		windowHeight = height;
	}

	protected void setWindowOffset(int xOffset, int yOffset) {
		windowXOffset = xOffset;
		windowYOffset = yOffset;
	}

	@Override
	protected void init() {
		guiLeft = (width - windowWidth) / 2;
		guiTop = (height - windowHeight) / 2;
		guiLeft += windowXOffset;
		guiTop += windowYOffset;
	}

	@Override
	public void tick() {
		for (GuiEventListener listener : children()) {
			if (listener instanceof TickableGuiEventListener tickable) {
				tickable.tick();
			}
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@SuppressWarnings("unchecked")
	protected <W extends GuiEventListener & Renderable & NarratableEntry> void addRenderableWidgets(W... widgets) {
		for (W widget : widgets) {
			addRenderableWidget(widget);
		}
	}

	protected <W extends GuiEventListener & Renderable & NarratableEntry> void addRenderableWidgets(Collection<W> widgets) {
		for (W widget : widgets) {
			addRenderableWidget(widget);
		}
	}

	protected void removeWidgets(GuiEventListener... widgets) {
		for (GuiEventListener widget : widgets) {
			removeWidget(widget);
		}
	}

	protected void removeWidgets(Collection<? extends GuiEventListener> widgets) {
		for (GuiEventListener widget : widgets) {
			removeWidget(widget);
		}
	}

	@Override
	protected void removeWidget(@Nullable GuiEventListener listener) {
		if (listener != null) {
			super.removeWidget(listener);
		}
	}

	protected final List<Renderable> getRenderables() {
		return this.renderables;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		float partialTicks = NavigatableSimiScreen.currentlyRenderingPreviousScreen
			? 0
			: AnimationTickHolder.getPartialTicksUI();
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();

		graphics.pose().pushMatrix();

		prepareFrame();
		renderWindowBackground(graphics, mouseX, mouseY, partialTicks);
		renderWindow(graphics, mouseX, mouseY, partialTicks);

		for (Renderable renderable : getRenderables()) {
			renderable.extractRenderState(graphics);
		}

		renderWindowForeground(graphics, mouseX, mouseY, partialTicks);
		endFrame();

		graphics.pose().popMatrix();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		boolean keyPressed = super.keyPressed(event);
		if (keyPressed || getFocused() instanceof EditBox) {
			return keyPressed;
		}
		if (getFocused() != null) {
			return false;
		}
		if (minecraft != null && minecraft.options.keyInventory.matches(event)) {
			onClose();
			return true;
		}

		boolean consumed = false;
		for (GuiEventListener widget : children()) {
			if (widget instanceof AbstractSimiWidget simiWidget) {
				if (simiWidget.keyPressed(event)) {
					consumed = true;
				}
			}
		}

		return consumed;
	}

	protected void prepareFrame() {}

	protected void renderWindowBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		// Screen.extractRenderStateWithTooltipAndSubtitles already invokes extractBackground(graphics) before extractRenderState(graphics).
	}

	protected abstract void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks);

	protected void renderWindowForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {}

	protected void endFrame() {}

	@Deprecated
	protected void debugWindowArea(GuiGraphicsExtractor graphics) {
		graphics.fill(guiLeft + windowWidth, guiTop + windowHeight, guiLeft, guiTop, 0xD3D3D3D3);
	}

	protected boolean isMouseOverWidget(AbstractWidget widget, int mouseX, int mouseY) {
		return widget.isMouseOver(mouseX, mouseY);
	}

	@Override
	@Nullable
	public GuiEventListener getFocused() {
		GuiEventListener focused = super.getFocused();
		if (focused instanceof AbstractWidget && !focused.isFocused())
			focused = null;
		setFocused(focused);
		return focused;
	}
}
