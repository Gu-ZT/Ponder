package net.createmod.catnip.gui;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableInt;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.catnip.gui.widget.BoxWidget;
import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public abstract class NavigatableSimiScreen extends AbstractSimiScreen {

	public static final Couple<Color> COLOR_NAV_ARROW = Couple.create(
		new Color(0x80_aa9999, true),
		new Color(0x30_aa9999)
	).map(Color::setImmutable);

	protected static boolean currentlyRenderingPreviousScreen = false;

	protected int depthPointX, depthPointY;
	public final LerpedFloat transition = LerpedFloat.linear()
		.startWithValue(0)
		.chase(0, .1f, LerpedFloat.Chaser.LINEAR);
	protected final LerpedFloat arrowAnimation = LerpedFloat.linear()
		.startWithValue(0)
		.chase(0, 0.075f, LerpedFloat.Chaser.LINEAR);
	@Nullable
	protected BoxWidget backTrack;

	public NavigatableSimiScreen() {
		Window window = Minecraft.getInstance().getWindow();
		depthPointX = window.getGuiScaledWidth() / 2;
		depthPointY = window.getGuiScaledHeight() / 2;
	}

	@Override
	public void onClose() {
		ScreenOpener.clearStack();
		super.onClose();
	}

	@Override
	public void tick() {
		super.tick();
		transition.tickChaser();
		arrowAnimation.tickChaser();
	}

	@Override
	protected void init() {
		super.init();

		backTrack = null;
		List<Screen> screenHistory = ScreenOpener.getScreenHistory();
		if (screenHistory.isEmpty())
			return;

		addRenderableWidget(backTrack = new BoxWidget(31, height - 31 - 20)
			.withBounds(20, 20)
			.withCustomBackground(BoxElement.COLOR_BACKGROUND_FLAT)
			.enableFade(0, 5)
			.withPadding(2, 2)
			.fade(1)
			.withCallback(() -> ScreenOpener.openPreviousScreen(this, null)));

		Screen previousScreen = screenHistory.get(0);
		if (previousScreen instanceof NavigatableSimiScreen screen) {
			screen.initBackTrackIcon(backTrack);
		} else {
			backTrack.showing(PonderGuiTextures.ICON_DISABLE);
		}
	}

	protected abstract void initBackTrackIcon(BoxWidget backTrack);

	protected Component backTrackingComponent() {
		if (ScreenOpener.getBackStepScreen() instanceof NavigatableSimiScreen) {
			return Lang.builder("catnip")
				.translate("gui.step_back")
				.component();
		}

		return Lang.builder("catnip")
			.translate("gui.exit")
			.component();
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (backTrack == null)
			return;

		int x = (int) Mth.lerp(arrowAnimation.getValue(partialTicks), -9, 21);
		int maxX = backTrack.getX() + backTrack.getWidth();
		Couple<Color> colors = COLOR_NAV_ARROW;

		if (x + 30 < backTrack.getX())
			UIRenderHelper.breadcrumbArrow(graphics, x + 30, height - 51, 0, maxX - (x + 30), 20, 5, colors);

		UIRenderHelper.breadcrumbArrow(graphics, x, height - 51, 0, 30, 20, 5, colors);
		UIRenderHelper.breadcrumbArrow(graphics, x - 30, height - 51, 0, 30, 20, 5, colors);

		if (backTrack.isHighlighted()) {
			Component component = backTrackingComponent();
			graphics.text(font, component, 41 - font.width(component) / 2, height - 16,
				UIRenderHelper.COLOR_TEXT_DARKER.getFirst().getRGB(), false);
			if (Mth.equal(arrowAnimation.getValue(), arrowAnimation.getChaseTarget())) {
				arrowAnimation.setValue(1);
				arrowAnimation.setValue(1);
			}
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics) {
		if (!isCurrentlyRenderingPreviousScreen())
			super.extractBackground(guiGraphics);
	}

	@Override
	protected void renderWindowBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (transition.getChaseTarget() == 0 || transition.settled()) {
			extractBackground(graphics);
			return;
		}

		extractBackground(graphics);

		Matrix3x2fStack ms = graphics.pose();

		Window window = minecraft.getWindow();
		float guiScaledWidth = window.getGuiScaledWidth();
		float guiScaledHeight = window.getGuiScaledHeight();

		Screen lastScreen = ScreenOpener.getPreviouslyRenderedScreen();
		float tValue = transition.getValue(partialTicks);
		float tValueAbsolute = Math.abs(tValue);

		if (lastScreen != null && lastScreen != this && !transition.settled()) {
			currentlyRenderingPreviousScreen = true;
			ms.pushMatrix();

			int dpx = (int) (guiScaledWidth / 2);
			int dpy = (int) (guiScaledHeight / 2);
			if (lastScreen instanceof NavigatableSimiScreen navigableScreen && tValue > 0) {
				dpx = navigableScreen.depthPointX;
				dpy = navigableScreen.depthPointY;
			}

			float lastScale = 1 + (0.2f * tValue);
			ms.translate(dpx, dpy);
			ms.scale(lastScale, lastScale);
			ms.translate(-dpx, -dpy);

			graphics.extractWithoutMouse(() -> lastScreen.extractRenderState(graphics));
			ms.popMatrix();
			graphics.nextStratum();
			currentlyRenderingPreviousScreen = false;
		}

		float scale = tValue > 0 ? 1 - 0.5f * (1 - tValueAbsolute) : 1 + .5f * (1 - tValueAbsolute);
		int dpx = (int) (guiScaledWidth / 2);
		int dpy = (int) (guiScaledHeight / 2);
		ms.translate(dpx, dpy);
		ms.scale(scale, scale);
		ms.translate(-dpx, -dpy);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_BACKSPACE) {
			ScreenOpener.openPreviousScreen(this, null);
			return true;
		}
		return super.keyPressed(event);
	}

	public void centerScalingOn(int x, int y) {
		depthPointX = x;
		depthPointY = y;
	}

	public void centerScalingOnMouse() {
		Window w = minecraft.getWindow();
		double mouseX = minecraft.mouseHandler.getScaledXPos(w);
		double mouseY = minecraft.mouseHandler.getScaledYPos(w);
		centerScalingOn((int) mouseX, (int) mouseY);
	}

	public boolean isEquivalentTo(NavigatableSimiScreen other) {
		return false;
	}

	public void shareContextWith(NavigatableSimiScreen other) {
	}

	protected void renderZeloBreadcrumbs(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		List<Screen> history = ScreenOpener.getScreenHistory();
		if (history.isEmpty())
			return;

		history.add(0, minecraft.gui.screen());
		int spacing = 20;

		List<String> names = new ArrayList<>();
		for (Screen screen : history)
			names.add(NavigatableSimiScreen.screenTitle(screen));

		int bWidth = 0;
		for (String name : names) {
			bWidth += font.width(name) + spacing;
		}

		MutableInt x = new MutableInt(width - bWidth);
		MutableInt y = new MutableInt(height - 18);
		MutableBoolean first = new MutableBoolean(true);

		if (x.getValue() < 25)
			x.setValue(25);

		graphics.nextStratum();
		names.forEach(s -> {
			int sWidth = font.width(s);
			UIRenderHelper.breadcrumbArrow(graphics, x.getValue(), y.getValue(), 0, sWidth + spacing, 14, spacing / 2,
				new Color(0xdd101010), new Color(0x44101010));
			graphics.text(font, s, x.getValue() + 5, y.getValue() + 3, first.getValue() ? 0xffeeffee : 0xffddeeff);
			first.setFalse();

			x.add(sWidth + spacing);
		});
	}

	public static boolean isCurrentlyRenderingPreviousScreen() {
		return currentlyRenderingPreviousScreen;
	}

	private static String screenTitle(@Nullable Screen screen) {
		if (screen instanceof NavigatableSimiScreen nav)
			return nav.getBreadcrumbTitle();
		return "<";
	}

	protected String getBreadcrumbTitle() {
		return this.getClass().getSimpleName();
	}
}
