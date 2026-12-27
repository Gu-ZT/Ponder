package net.createmod.catnip.gui.element;

import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.gui.ILightingSettings;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Picture-in-Picture render state for Vulkan/OpenGL-safe 3D rendering of
 * {@link BlockState}, {@link BlockEntity}, {@link net.minecraft.world.level.material.Fluid},
 * and Flywheel {@link PartialModel} elements inside GUIs.
 */
public record GuiGameElementRenderState(
	Matrix3x2f pose,
	@Nullable ScreenRectangle scissorArea,
	int x0,
	int y0,
	int x1,
	int y1,
	float originX,
	float originY,
	float renderScale,
	float xLocal,
	float yLocal,
	float zLocal,
	float xRot,
	float yRot,
	float zRot,
	float rotOffsetX,
	float rotOffsetY,
	float rotOffsetZ,
	int color,
	@Nullable ILightingSettings customLighting,
	@Nullable BlockState blockState,
	@Nullable BlockEntity blockEntity,
	@Nullable PartialModel partialModel,
	int guiScale
) implements PictureInPictureRenderState {

	@Override
	public float scale() {
		return 1.0f;
	}

	@Override
	public ScreenRectangle bounds() {
		return PictureInPictureRenderState.getBounds(x0, y0, x1, y1, pose, scissorArea);
	}
}
