package net.createmod.catnip.render;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockAndLightGetter;

public interface SuperByteBuffer extends TransformStack<SuperByteBuffer> {
	static int maxLight(int packedLight1, int packedLight2) {
		int blockLight1 = LightCoordsUtil.block(packedLight1);
		int skyLight1 = LightCoordsUtil.sky(packedLight1);
		int blockLight2 = LightCoordsUtil.block(packedLight2);
		int skyLight2 = LightCoordsUtil.sky(packedLight2);
		return LightCoordsUtil.pack(Math.max(blockLight1, blockLight2), Math.max(skyLight1, skyLight2));
	}

	void renderInto(PoseStack ms, VertexConsumer consumer);

	default void renderInto(PoseStack.Pose pose, VertexConsumer consumer) {
		PoseStack ms = new PoseStack();
		ms.last().pose().set(pose.pose());
		ms.last().normal().set(pose.normal());
		renderInto(ms, consumer);
	}

	default void submitInto(PoseStack ms, SubmitNodeCollector collector, RenderType renderType) {
		collector.submitCustomGeometry(ms, renderType, this::renderInto);
	}

	boolean isEmpty();

	PoseStack getTransforms();

	@Override
	SuperByteBuffer pushPose();

	@Override
	SuperByteBuffer popPose();

	SuperByteBuffer reset();

	SuperByteBuffer color(int color);

	SuperByteBuffer color(int r, int g, int b, int a);

	SuperByteBuffer color(float r, float g, float b, float a);

	default SuperByteBuffer color(Color color) {
		return this.color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
	}

	SuperByteBuffer disableDiffuse();

	SuperByteBuffer shiftUV(SpriteShiftEntry entry);

	SuperByteBuffer shiftUVScrolling(SpriteShiftEntry entry, float scrollU, float scrollV);

	default SuperByteBuffer shiftUVScrolling(SpriteShiftEntry entry, float scrollV) {
		return this.shiftUVScrolling(entry, 0, scrollV);
	}

	SuperByteBuffer shiftUVtoSheet(SpriteShiftEntry entry, float uTarget, float vTarget, int sheetSize);

	SuperByteBuffer overlay(int overlay);

	SuperByteBuffer light(int packedLight);

	SuperByteBuffer useLevelLight(BlockAndLightGetter level);

	SuperByteBuffer useLevelLight(BlockAndLightGetter level, Matrix4f lightTransform);

	default SuperByteBuffer rotate(Direction.Axis axis, float radians) {
		return rotate(radians, axis);
	}

	default void delete() {}

	@FunctionalInterface
	interface SpriteShiftFunc {
		void shift(float u, float v, Output output);

		interface Output {
			void accept(float u, float v);
		}
	}

	class ShiftOutput implements SpriteShiftFunc.Output {
		public float u;
		public float v;

		@Override
		public void accept(float u, float v) {
			this.u = u;
			this.v = v;
		}
	}
}
