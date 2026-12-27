package net.createmod.catnip.render;

import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockAndLightGetter;

public class ShadeSeparatingSuperByteBuffer implements SuperByteBuffer {
	private static final Long2IntMap WORLD_LIGHT_CACHE = new Long2IntOpenHashMap();

	private final TemplateMesh template;
	private final int[] shadeSwapVertices;

	private final PoseStack transforms = new PoseStack();

	private float r, g, b, a;
	private boolean hasCustomColor;
	private boolean disableDiffuse;

	@Nullable
	private SpriteShiftFunc spriteShiftFunc;

	private boolean hasCustomOverlay;
	private int overlay;

	private boolean hasCustomLight;
	private int packedLight;
	private boolean useLevelLight;
	@Nullable
	private BlockAndLightGetter levelWithLight;
	@Nullable
	private Matrix4f lightTransform;
	private final boolean invertFakeDiffuseNormal;

	private final Matrix4f modelMat = new Matrix4f();
	private final Matrix3f normalMat = new Matrix3f();
	private final Vector4f pos = new Vector4f();
	private final Vector3f normal = new Vector3f();
	private final ShiftOutput shiftOutput = new ShiftOutput();
	private final Vector4f lightPos = new Vector4f();

	public ShadeSeparatingSuperByteBuffer(TemplateMesh template, int[] shadeSwapVertices, boolean invertFakeDiffuseNormal) {
		this.template = template;
		this.shadeSwapVertices = shadeSwapVertices;
		this.invertFakeDiffuseNormal = invertFakeDiffuseNormal;
		reset();
	}

	public ShadeSeparatingSuperByteBuffer(TemplateMesh template, int[] shadeSwapVertices) {
		this(template, shadeSwapVertices, false);
	}

	public ShadeSeparatingSuperByteBuffer(TemplateMesh template) {
		this(template, new int[0]);
	}

	@Override
	public void submitInto(PoseStack ms, SubmitNodeCollector collector, RenderType renderType) {
		if (isEmpty()) {
			reset();
			return;
		}

		final Matrix4f snapLocalPose = new Matrix4f(transforms.last().pose());
		final Matrix3f snapLocalNormal = new Matrix3f(transforms.last().normal());
		final boolean snapHasColor = hasCustomColor;
		final float snapR = r;
		final float snapG = g;
		final float snapB = b;
		final float snapA = a;
		final SpriteShiftFunc snapShift = spriteShiftFunc;
		final int snapOverlay = hasCustomOverlay ? overlay : OverlayTexture.NO_OVERLAY;
		final boolean snapHasLight = hasCustomLight;
		final int snapPackedLight = packedLight;
		final boolean snapUseLevelLight = useLevelLight;
		final BlockAndLightGetter snapLevel = levelWithLight;
		final Matrix4f snapLightTransform = lightTransform != null ? new Matrix4f(lightTransform) : null;

		reset();

		collector.submitCustomGeometry(ms, renderType, (pose, consumer) -> renderSnapshot(
			pose,
			consumer,
			snapLocalPose,
			snapLocalNormal,
			snapHasColor,
			snapR,
			snapG,
			snapB,
			snapA,
			snapShift,
			snapOverlay,
			snapHasLight,
			snapPackedLight,
			snapUseLevelLight,
			snapLevel,
			snapLightTransform
		));
	}

	private void renderSnapshot(
		PoseStack.Pose inputPose,
		VertexConsumer builder,
		Matrix4f localTransforms,
		Matrix3f localNormalTransforms,
		boolean snapHasColor,
		float snapR,
		float snapG,
		float snapB,
		float snapA,
		@Nullable SpriteShiftFunc snapShift,
		int resolvedOverlay,
		boolean snapHasLight,
		int snapPackedLight,
		boolean snapUseLevelLight,
		@Nullable BlockAndLightGetter snapLevel,
		@Nullable Matrix4f snapLightTransform
	) {
		Long2IntMap lightCache = snapUseLevelLight && snapLevel != null ? new Long2IntOpenHashMap() : null;

		Matrix4f modelMat = new Matrix4f(inputPose.pose()).mul(localTransforms);
		Matrix3f normalMat = new Matrix3f(inputPose.normal()).mul(localNormalTransforms);

		Vector4f pos = new Vector4f();
		Vector3f normal = new Vector3f(0f, 1f, 0f);
		ShiftOutput shiftOutput = new ShiftOutput();
		Vector4f lightPos = new Vector4f();

		int vertexCount = template.vertexCount();
		for (int i = 0; i < vertexCount; i++) {
			if ((i & 3) == 0) {
				computeQuadNormal(template, i, vertexCount, normalMat, normal);
			}

			float x = template.x(i);
			float y = template.y(i);
			float z = template.z(i);
			pos.set(x, y, z, 1.0f);
			pos.mul(modelMat);

			int color = template.color(i);
			if (snapHasColor) {
				int cr = (int) (ARGB.red(color) * snapR);
				int cg = (int) (ARGB.green(color) * snapG);
				int cb = (int) (ARGB.blue(color) * snapB);
				int ca = (int) (ARGB.alpha(color) * snapA);
				color = ARGB.color(
					Math.clamp(ca, 0, 255),
					Math.clamp(cr, 0, 255),
					Math.clamp(cg, 0, 255),
					Math.clamp(cb, 0, 255)
				);
			}

			float u = template.u(i);
			float v = template.v(i);
			if (snapShift != null) {
				snapShift.shift(u, v, shiftOutput);
				u = shiftOutput.u;
				v = shiftOutput.v;
			}

			int light = template.light(i);
			if (snapHasLight) {
				light = SuperByteBuffer.maxLight(light, snapPackedLight);
			}
			if (snapUseLevelLight && snapLevel != null && lightCache != null) {
				lightPos.set(((x - .5f) * 15 / 16f) + .5f, (y - .5f) * 15 / 16f + .5f, (z - .5f) * 15 / 16f + .5f, 1f);
				lightPos.mul(localTransforms);
				if (snapLightTransform != null) {
					lightPos.mul(snapLightTransform);
				}
				BlockPos blockPos = BlockPos.containing(lightPos.x(), lightPos.y(), lightPos.z());
				int levelLight = lightCache.computeIfAbsent(blockPos.asLong(), $ -> LightCoordsUtil.getLightCoords(snapLevel, blockPos));
				light = SuperByteBuffer.maxLight(light, levelLight);
			}

			builder.addVertex(pos.x(), pos.y(), pos.z())
				.setColor(color)
				.setUv(u, v)
				.setOverlay(resolvedOverlay)
				.setLight(light)
				.setNormal(normal.x(), normal.y(), normal.z());
		}
	}

	@Override
	public void renderInto(PoseStack input, VertexConsumer builder) {
		if (isEmpty()) {
			reset();
			return;
		}

		if (useLevelLight) {
			WORLD_LIGHT_CACHE.clear();
		}

		Matrix4f modelMat = this.modelMat.set(input.last().pose());
		Matrix4f localTransforms = transforms.last().pose();
		modelMat.mul(localTransforms);

		Matrix3f normalMat = this.normalMat.set(input.last().normal());
		Matrix3f localNormalTransforms = transforms.last().normal();
		normalMat.mul(localNormalTransforms);

		Vector4f pos = this.pos;
		Vector3f normal = this.normal;
		ShiftOutput shiftOutput = this.shiftOutput;
		Vector4f lightPos = this.lightPos;

		boolean shaded = true;
		int shadeSwapIndex = 0;
		int nextShadeSwapVertex = shadeSwapIndex < shadeSwapVertices.length ? shadeSwapVertices[shadeSwapIndex] : -1;

		int resolvedOverlay = hasCustomOverlay ? overlay : OverlayTexture.NO_OVERLAY;
		int vertexCount = template.vertexCount();
		normal.set(0f, 1f, 0f);
		for (int i = 0; i < vertexCount; i++) {
			if (i == nextShadeSwapVertex) {
				shaded = !shaded;
				shadeSwapIndex++;
				nextShadeSwapVertex = shadeSwapIndex < shadeSwapVertices.length ? shadeSwapVertices[shadeSwapIndex] : -1;
			}

			if ((i & 3) == 0) {
				computeQuadNormal(template, i, vertexCount, normalMat, normal);
			}

			float x = template.x(i);
			float y = template.y(i);
			float z = template.z(i);
			pos.set(x, y, z, 1.0f);
			pos.mul(modelMat);

			int color = template.color(i);
			if (hasCustomColor) {
				int cr = (int) (ARGB.red(color) * r);
				int cg = (int) (ARGB.green(color) * g);
				int cb = (int) (ARGB.blue(color) * b);
				int ca = (int) (ARGB.alpha(color) * a);
				color = ARGB.color(
					Math.clamp(ca, 0, 255),
					Math.clamp(cr, 0, 255),
					Math.clamp(cg, 0, 255),
					Math.clamp(cb, 0, 255)
				);
			}

			float u = template.u(i);
			float v = template.v(i);
			if (spriteShiftFunc != null) {
				spriteShiftFunc.shift(u, v, shiftOutput);
				u = shiftOutput.u;
				v = shiftOutput.v;
			}

			int light = template.light(i);
			if (hasCustomLight) {
				light = SuperByteBuffer.maxLight(light, packedLight);
			}
			if (useLevelLight && levelWithLight != null) {
				lightPos.set(((x - .5f) * 15 / 16f) + .5f, (y - .5f) * 15 / 16f + .5f, (z - .5f) * 15 / 16f + .5f, 1f);
				lightPos.mul(localTransforms);
				if (lightTransform != null) {
					lightPos.mul(lightTransform);
				}
				light = SuperByteBuffer.maxLight(light, getLight(levelWithLight, lightPos));
			}

			builder.addVertex(pos.x(), pos.y(), pos.z())
				.setColor(color)
				.setUv(u, v)
				.setOverlay(resolvedOverlay)
				.setLight(light)
				.setNormal(normal.x(), normal.y(), normal.z());
		}

		reset();
	}

	private static void computeQuadNormal(TemplateMesh template, int quadStart, int vertexCount, Matrix3f normalMat, Vector3f out) {
		if (quadStart + 2 < vertexCount) {
			float x0 = template.x(quadStart);
			float y0 = template.y(quadStart);
			float z0 = template.z(quadStart);
			float e1x = template.x(quadStart + 1) - x0;
			float e1y = template.y(quadStart + 1) - y0;
			float e1z = template.z(quadStart + 1) - z0;
			float e2x = template.x(quadStart + 2) - x0;
			float e2y = template.y(quadStart + 2) - y0;
			float e2z = template.z(quadStart + 2) - z0;
			float nx = e1y * e2z - e1z * e2y;
			float ny = e1z * e2x - e1x * e2z;
			float nz = e1x * e2y - e1y * e2x;
			float lenSq = nx * nx + ny * ny + nz * nz;
			if (lenSq > 1e-12f) {
				out.set(nx, ny, nz).mul(normalMat);
				float tLenSq = out.lengthSquared();
				if (tLenSq > 1e-12f) {
					out.mul((float) (1.0 / Math.sqrt(tLenSq)));
					return;
				}
			}
		}
		out.set(0f, 1f, 0f).mul(normalMat);
		float lenSq = out.lengthSquared();
		if (lenSq > 1e-12f) {
			out.mul((float) (1.0 / Math.sqrt(lenSq)));
		} else {
			out.set(0f, 1f, 0f);
		}
	}

	@Override
	public SuperByteBuffer reset() {
		while (!transforms.isEmpty())
			transforms.popPose();
		transforms.pushPose();

		r = 1;
		g = 1;
		b = 1;
		a = 1;
		hasCustomColor = false;
		disableDiffuse = false;
		spriteShiftFunc = null;
		hasCustomOverlay = false;
		overlay = OverlayTexture.NO_OVERLAY;
		hasCustomLight = false;
		packedLight = 0;
		useLevelLight = false;
		levelWithLight = null;
		lightTransform = null;
		return this;
	}

	@Override
	public boolean isEmpty() {
		return template.isEmpty();
	}

	@Override
	public PoseStack getTransforms() {
		return transforms;
	}

	@Override
	public SuperByteBuffer pushPose() {
		transforms.pushPose();
		return this;
	}

	@Override
	public SuperByteBuffer popPose() {
		transforms.popPose();
		return this;
	}

	@Override
	public SuperByteBuffer mulPose(Matrix4fc pose) {
		transforms.last().pose().mul(pose);
		return this;
	}

	@Override
	public SuperByteBuffer mulNormal(Matrix3fc normal) {
		transforms.last().normal().mul(normal);
		return this;
	}

	@Override
	public SuperByteBuffer translate(float x, float y, float z) {
		transforms.translate(x, y, z);
		return this;
	}

	@Override
	public SuperByteBuffer rotate(Quaternionfc quaternion) {
		PoseStack.Pose pose = transforms.last();
		pose.pose().rotate(quaternion);
		pose.normal().rotate(quaternion);
		return this;
	}

	@Override
	public SuperByteBuffer rotateAround(Quaternionfc quaternion, float x, float y, float z) {
		PoseStack.Pose pose = transforms.last();
		pose.pose().rotateAround(quaternion, x, y, z);
		pose.normal().rotate(quaternion);
		return this;
	}

	@Override
	public SuperByteBuffer scale(float factorX, float factorY, float factorZ) {
		transforms.scale(factorX, factorY, factorZ);
		return this;
	}

	@Override
	public SuperByteBuffer color(float r, float g, float b, float a) {
		this.r = r;
		this.g = g;
		this.b = b;
		this.a = a;
		this.hasCustomColor = true;
		return this;
	}

	@Override
	public SuperByteBuffer color(int r, int g, int b, int a) {
		return color(r / 255.0f, g / 255.0f, b / 255.0f, a / 255.0f);
	}

	@Override
	public SuperByteBuffer color(int color) {
		return color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, 255);
	}

	@Override
	public SuperByteBuffer disableDiffuse() {
		disableDiffuse = true;
		return this;
	}

	@Override
	public SuperByteBuffer shiftUV(SpriteShiftEntry entry) {
		spriteShiftFunc = (u, v, output) -> output.accept(entry.getTargetU(u), entry.getTargetV(v));
		return this;
	}

	@Override
	public SuperByteBuffer shiftUVScrolling(SpriteShiftEntry entry, float scrollU, float scrollV) {
		spriteShiftFunc = (u, v, output) -> {
			float targetU = u - entry.getOriginal().getU0() + entry.getTarget().getU0() + scrollU;
			float targetV = v - entry.getOriginal().getV0() + entry.getTarget().getV0() + scrollV;
			output.accept(targetU, targetV);
		};
		return this;
	}

	@Override
	public SuperByteBuffer shiftUVtoSheet(SpriteShiftEntry entry, float uTarget, float vTarget, int sheetSize) {
		spriteShiftFunc = (u, v, output) -> {
			float targetU = entry.getTarget()
				.getU((SpriteShiftEntry.getUnInterpolatedU(entry.getOriginal(), u) / sheetSize) + uTarget);
			float targetV = entry.getTarget()
				.getV((SpriteShiftEntry.getUnInterpolatedV(entry.getOriginal(), v) / sheetSize) + vTarget);
			output.accept(targetU, targetV);
		};
		return this;
	}

	@Override
	public SuperByteBuffer overlay(int overlay) {
		hasCustomOverlay = true;
		this.overlay = overlay;
		return this;
	}

	@Override
	public SuperByteBuffer light(int packedLight) {
		hasCustomLight = true;
		this.packedLight = packedLight;
		return this;
	}

	@Override
	public SuperByteBuffer useLevelLight(BlockAndLightGetter level) {
		useLevelLight = true;
		levelWithLight = level;
		return this;
	}

	@Override
	public SuperByteBuffer useLevelLight(BlockAndLightGetter level, Matrix4f lightTransform) {
		useLevelLight = true;
		levelWithLight = level;
		this.lightTransform = lightTransform;
		return this;
	}

	private static int getLight(BlockAndLightGetter world, Vector4f lightPos) {
		BlockPos pos = BlockPos.containing(lightPos.x(), lightPos.y(), lightPos.z());
		return WORLD_LIGHT_CACHE.computeIfAbsent(pos.asLong(), $ -> LightCoordsUtil.getLightCoords(world, pos));
	}
}
