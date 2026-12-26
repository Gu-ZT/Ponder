package net.createmod.ponder.foundation.ui;

import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.ponder.foundation.PonderScene;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

public record PonderSceneRenderState(
	Matrix3x2f pose,
	PonderScene scene,
	int width,
	int height,
	double slide,
	LerpedFloat finishingFlash,
	float partialTicks,
	int screenWidth,
	int screenHeight,
	int guiScale
) implements PictureInPictureRenderState {

	@Override
	public int x0() {
		return 0;
	}

	@Override
	public int y0() {
		return 0;
	}

	@Override
	public int x1() {
		return Math.max(1, screenWidth / Math.max(1, guiScale));
	}

	@Override
	public int y1() {
		return Math.max(1, screenHeight / Math.max(1, guiScale));
	}

	@Override
	public float scale() {
		return 1;
	}

	@Override
	public @Nullable ScreenRectangle scissorArea() {
		return null;
	}

	@Override
	public ScreenRectangle bounds() {
		return PictureInPictureRenderState.getBounds(x0(), y0(), x1(), y1(), pose, null);
	}
}
