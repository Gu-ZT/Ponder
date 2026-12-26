package net.createmod.catnip.gui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.animation.LerpedFloat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public class ScreenOpener {
	private static final Deque<Screen> backStack = new ArrayDeque<>();
	@Nullable
	private static Screen backSteppedFrom = null;

	public static void open(@Nullable Screen screen) {
		open(Minecraft.getInstance().gui.screen(), screen);
	}

	public static void open(@Nullable Screen current, @Nullable Screen toOpen) {
		backSteppedFrom = null;
		if (current != null) {
			if (backStack.size() >= 15)
				backStack.pollLast();
			backStack.push(current);
		} else {
			backStack.clear();
		}
		openScreen(toOpen);
	}

	public static void openPreviousScreen(Screen current, @Nullable Screen screenWithContext) {
		if (backStack.isEmpty())
			return;
		backSteppedFrom = current;
		Screen previousScreen = backStack.pop();
		if (previousScreen instanceof NavigatableSimiScreen previousNavScreen) {
			if (screenWithContext instanceof NavigatableSimiScreen navWithContext) {
				navWithContext.shareContextWith(previousNavScreen);
			}
			previousNavScreen.transition
				.startWithValue(-0.001)
				.chase(-1, .3f, LerpedFloat.Chaser.EXP);
		}
		openScreen(previousScreen);
	}

	public static void transitionTo(@Nullable Screen screen) {
		if (screen instanceof NavigatableSimiScreen navScreen) {
			if (tryBackTracking(navScreen))
				return;
			navScreen.transition.startWithValue(0.001)
				.chase(1, .3f, LerpedFloat.Chaser.EXP);
		}
		open(screen);
	}

	private static boolean tryBackTracking(NavigatableSimiScreen screen) {
		List<Screen> screenHistory = getScreenHistory();
		if (screenHistory.isEmpty())
			return false;
		Screen previouslyRenderedScreen = screenHistory.get(0);
		if (!(previouslyRenderedScreen instanceof NavigatableSimiScreen prevNav))
			return false;
		if (!screen.isEquivalentTo(prevNav))
			return false;

		Screen current = Minecraft.getInstance().gui.screen();
		if (current != null) {
			openPreviousScreen(current, screen);
			return true;
		}
		return false;
	}

	public static void clearStack() {
		backStack.clear();
	}

	public static List<Screen> getScreenHistory() {
		return new ArrayList<>(backStack);
	}

	@Nullable
	public static Screen getBackStepScreen() {
		return backStack.peek();
	}

	@Nullable
	public static Screen getPreviouslyRenderedScreen() {
		return backSteppedFrom != null ? backSteppedFrom : backStack.peek();
	}

	private static void openScreen(@Nullable Screen screen) {
		Minecraft.getInstance().schedule(() -> {
			Minecraft.getInstance().gui.setScreen(screen);
			Screen previouslyRenderedScreen = getPreviouslyRenderedScreen();
			if (previouslyRenderedScreen != null && screen instanceof NavigatableSimiScreen) {
				previouslyRenderedScreen.init(screen.width, screen.height);
			}
		});
	}
}
