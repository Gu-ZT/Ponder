package net.createmod.catnip.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockAndLightGetter;

@Deprecated(forRemoval = true)
public class DefaultSuperByteBuffer implements SuperByteBuffer {

	protected ByteBuffer template;
	protected int formatSize;

	// Vertex Position
	protected PoseStack transforms;

	// Vertex Coloring
	protected boolean shouldColor;
	protected int r, g, b, a;
	protected boolean disableDiffuse;

	// Vertex Texture Coordinates
	@Nullable
	protected SpriteShiftFunc spriteShiftFunc;

	// Vertex Overlay Color
	protected boolean hasOverlay;
	protected int overlay = OverlayTexture.NO_OVERLAY;

	// Vertex Lighting
	protected boolean useWorldLight;
	@Nullable
	protected BlockAndLightGetter levelWithLight;
	@Nullable
	protected Matrix4f lightTransform;
	protected boolean hasCustomLight;
	protected int packedLightCoordinates;
	protected boolean hybridLight;

	// Temporary
	protected static final Long2IntMap WORLD_LIGHT_CACHE = new Long2IntOpenHashMap();

	private final ShiftOutput shiftOutput = new ShiftOutput();

	public DefaultSuperByteBuffer(MeshData data) {
		ByteBuffer rendered = data.vertexBuffer();
		MeshData.DrawState drawState = data.drawState();

		rendered.order(ByteOrder.nativeOrder());

		formatSize = DefaultVertexFormat.BLOCK.getVertexSize();
		int size = drawState.vertexCount() * formatSize;

		template = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());
		template.order(rendered.order());
		template.limit(Math.min(size, rendered.limit()));
		ByteBuffer slice = rendered.slice().order(rendered.order());
		slice.limit(template.limit());
		template.put(slice);
		template.flip();

		transforms = new PoseStack();
		transforms.pushPose();
	}

	@Override
	public void submitInto(PoseStack ms, SubmitNodeCollector collector, RenderType renderType) {
		if (isEmpty()) {
			reset();
			return;
		}

		final Matrix4f snapLocalPose = new Matrix4f(transforms.last().pose());
		final Matrix3f snapLocalNormal = new Matrix3f(transforms.last().normal());
		final boolean snapShouldColor = shouldColor;
		final int snapR = r;
		final int snapG = g;
		final int snapB = b;
		final int snapA = a;
		final SpriteShiftFunc snapShift = spriteShiftFunc;
		final int snapOverlay = hasOverlay ? overlay : OverlayTexture.NO_OVERLAY;
		final boolean snapUseWorldLight = useWorldLight;
		final BlockAndLightGetter snapLevel = levelWithLight;
		final Matrix4f snapLightTransform = lightTransform != null ? new Matrix4f(lightTransform) : null;
		final boolean snapHasLight = hasCustomLight;
		final int snapPackedLight = packedLightCoordinates;
		final boolean snapHybridLight = hybridLight;

		reset();

		collector.submitCustomGeometry(ms, renderType, (pose, consumer) -> renderSnapshot(
			pose,
			consumer,
			snapLocalPose,
			snapLocalNormal,
			snapShouldColor,
			snapR,
			snapG,
			snapB,
			snapA,
			snapShift,
			snapOverlay,
			snapUseWorldLight,
			snapLevel,
			snapLightTransform,
			snapHasLight,
			snapPackedLight,
			snapHybridLight
		));
	}

	private void renderSnapshot(
		PoseStack.Pose inputPose,
		VertexConsumer consumer,
		Matrix4f localTransforms,
		Matrix3f localNormalTransforms,
		boolean snapShouldColor,
		int snapR,
		int snapG,
		int snapB,
		int snapA,
		@Nullable SpriteShiftFunc snapShift,
		int resolvedOverlay,
		boolean snapUseWorldLight,
		@Nullable BlockAndLightGetter snapLevel,
		@Nullable Matrix4f snapLightTransform,
		boolean snapHasLight,
		int snapPackedLight,
		boolean snapHybridLight
	) {
		Long2IntMap lightCache = snapUseWorldLight ? new Long2IntOpenHashMap() : null;
		Matrix4f modelMatrix = new Matrix4f(inputPose.pose()).mul(localTransforms);
		Matrix3f normalMatrix = new Matrix3f(inputPose.normal()).mul(localNormalTransforms);

		int count = vertexCount();
		Vector3f normal = new Vector3f(0f, 1f, 0f);
		Vector4f pos = new Vector4f();
		Vector4f lightPos = new Vector4f();
		ShiftOutput shiftOut = new ShiftOutput();

		for (int i = 0; i < count; i++) {
			if ((i & 3) == 0) {
				computeQuadNormal(i, count, normalMatrix, normal);
			}

			float x = getX(i);
			float y = getY(i);
			float z = getZ(i);

			pos.set(x, y, z, 1F).mul(modelMatrix);

			consumer.addVertex(pos.x(), pos.y(), pos.z());

			int cr, cg, cb, ca;
			if (snapShouldColor) {
				cr = snapR;
				cg = snapG;
				cb = snapB;
				ca = snapA;
			} else {
				cr = getR(i) & 0xFF;
				cg = getG(i) & 0xFF;
				cb = getB(i) & 0xFF;
				ca = getA(i) & 0xFF;
			}
			consumer.setColor(cr, cg, cb, ca);

			float u = getU(i);
			float v = getV(i);
			if (snapShift != null) {
				snapShift.shift(u, v, shiftOut);
				u = shiftOut.u;
				v = shiftOut.v;
			}
			consumer.setUv(u, v);
			consumer.setOverlay(resolvedOverlay);

			int light;
			if (snapUseWorldLight && lightCache != null) {
				lightPos.set(((x - .5f) * 15 / 16f) + .5f, (y - .5f) * 15 / 16f + .5f, (z - .5f) * 15 / 16f + .5f, 1f);
				lightPos.mul(localTransforms);
				if (snapLightTransform != null) {
					lightPos.mul(snapLightTransform);
				}
				BlockAndLightGetter lightLevel = snapLevel != null ? snapLevel : Minecraft.getInstance().level;
				if (lightLevel != null) {
					BlockPos blockPos = BlockPos.containing(lightPos.x(), lightPos.y(), lightPos.z());
					light = lightCache.computeIfAbsent(blockPos.asLong(), $ -> LightCoordsUtil.getLightCoords(lightLevel, blockPos));
				} else {
					light = getLight(i);
				}
				if (snapHasLight) {
					light = SuperByteBuffer.maxLight(light, snapPackedLight);
				}
			} else if (snapHasLight) {
				light = snapPackedLight;
			} else {
				light = getLight(i);
			}

			if (snapHybridLight) {
				consumer.setLight(SuperByteBuffer.maxLight(light, getLight(i)));
			} else {
				consumer.setLight(light);
			}

			consumer.setNormal(normal.x(), normal.y(), normal.z());
		}
	}

	@Override
	public void renderInto(PoseStack ms, VertexConsumer consumer) {
		if (isEmpty())
			return;

		Matrix4f modelMatrix = new Matrix4f(ms.last().pose());
		Matrix4f localTransforms = transforms.last().pose();
		modelMatrix.mul(localTransforms);

		Matrix3f normalMatrix = new Matrix3f(ms.last().normal());
		normalMatrix.mul(transforms.last().normal());

		int resolvedOverlay = hasOverlay ? overlay : OverlayTexture.NO_OVERLAY;
		int count = vertexCount();
		Vector3f normal = new Vector3f(0f, 1f, 0f);

		for (int i = 0; i < count; i++) {
			if ((i & 3) == 0) {
				computeQuadNormal(i, count, normalMatrix, normal);
			}

			float x = getX(i);
			float y = getY(i);
			float z = getZ(i);

			Vector4f pos = new Vector4f(x, y, z, 1F);
			Vector4f lightPos = new Vector4f(x, y, z, 1F);
			pos.mul(modelMatrix);
			lightPos.mul(localTransforms);

			consumer.addVertex(pos.x(), pos.y(), pos.z());

			int cr, cg, cb, ca;
			if (shouldColor) {
				cr = this.r;
				cg = this.g;
				cb = this.b;
				ca = this.a;
			} else {
				cr = getR(i) & 0xFF;
				cg = getG(i) & 0xFF;
				cb = getB(i) & 0xFF;
				ca = getA(i) & 0xFF;
			}
			consumer.setColor(cr, cg, cb, ca);

			float u = getU(i);
			float v = getV(i);

			if (spriteShiftFunc != null) {
				spriteShiftFunc.shift(u, v, shiftOutput);
				u = shiftOutput.u;
				v = shiftOutput.v;
			}

			consumer.setUv(u, v);
			consumer.setOverlay(resolvedOverlay);

			int light;
			if (useWorldLight) {
				lightPos.set(((x - .5f) * 15 / 16f) + .5f, (y - .5f) * 15 / 16f + .5f, (z - .5f) * 15 / 16f + .5f, 1f);
				lightPos.mul(localTransforms);
				if (lightTransform != null) {
					lightPos.mul(lightTransform);
				}

				BlockAndLightGetter lightLevel = levelWithLight != null ? levelWithLight : Minecraft.getInstance().level;
				light = lightLevel != null ? getLight(lightLevel, lightPos) : getLight(i);
				if (hasCustomLight) {
					light = SuperByteBuffer.maxLight(light, packedLightCoordinates);
				}
			} else if (hasCustomLight) {
				light = packedLightCoordinates;
			} else {
				light = getLight(i);
			}

			if (hybridLight) {
				consumer.setLight(SuperByteBuffer.maxLight(light, getLight(i)));
			} else {
				consumer.setLight(light);
			}

			consumer.setNormal(normal.x(), normal.y(), normal.z());
		}

		reset();
	}

	private void computeQuadNormal(int quadStart, int vertexCount, Matrix3f normalMat, Vector3f out) {
		if (quadStart + 2 < vertexCount) {
			float x0 = getX(quadStart);
			float y0 = getY(quadStart);
			float z0 = getZ(quadStart);
			float e1x = getX(quadStart + 1) - x0;
			float e1y = getY(quadStart + 1) - y0;
			float e1z = getZ(quadStart + 1) - z0;
			float e2x = getX(quadStart + 2) - x0;
			float e2y = getY(quadStart + 2) - y0;
			float e2z = getZ(quadStart + 2) - z0;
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
	public DefaultSuperByteBuffer reset() {
		while (!transforms.isEmpty())
			transforms.popPose();

		transforms.pushPose();

		shouldColor = false;
		r = 0;
		g = 0;
		b = 0;
		a = 0;
		disableDiffuse = false;
		spriteShiftFunc = null;
		hasOverlay = false;
		overlay = OverlayTexture.NO_OVERLAY;
		useWorldLight = false;
		levelWithLight = null;
		lightTransform = null;
		hasCustomLight = false;
		packedLightCoordinates = 0;
		hybridLight = false;

		WORLD_LIGHT_CACHE.clear();

		return this;
	}

	@Override
	public boolean isEmpty() {
		return template.limit() == 0;
	}

	@Override
	public PoseStack getTransforms() {
		return transforms;
	}

	@Override
	public DefaultSuperByteBuffer translate(float x, float y, float z) {
		transforms.translate(x, y, z);
		return this;
	}

	@Override
	public DefaultSuperByteBuffer scale(float factorX, float factorY, float factorZ) {
		transforms.scale(factorX, factorY, factorZ);
		return this;
	}

	@Override
	public DefaultSuperByteBuffer pushPose() {
		transforms.pushPose();
		return this;
	}

	@Override
	public DefaultSuperByteBuffer popPose() {
		transforms.popPose();
		return this;
	}

	@Override
	public DefaultSuperByteBuffer mulPose(Matrix4fc matrix4fc) {
		transforms.last().pose().mul(matrix4fc);
		return this;
	}

	@Override
	public DefaultSuperByteBuffer mulNormal(Matrix3fc matrix3fc) {
		transforms.last().normal().mul(matrix3fc);
		return this;
	}

	@Override
	public DefaultSuperByteBuffer rotate(Quaternionfc quaternion) {
		PoseStack.Pose pose = transforms.last();
		pose.pose().rotate(quaternion);
		pose.normal().rotate(quaternion);
		return this;
	}

	@Override
	public DefaultSuperByteBuffer rotateAround(Quaternionfc quaternion, float x, float y, float z) {
		PoseStack.Pose pose = transforms.last();
		pose.pose().rotateAround(quaternion, x, y, z);
		pose.normal().rotate(quaternion);
		return this;
	}

	@Override
	public DefaultSuperByteBuffer color(int color) {
		shouldColor = true;
		r = ((color >> 16) & 0xFF);
		g = ((color >> 8) & 0xFF);
		b = (color & 0xFF);
		a = 255;
		return this;
	}

	@Override
	public DefaultSuperByteBuffer color(int r, int g, int b, int a) {
		shouldColor = true;
		this.r = r;
		this.g = g;
		this.b = b;
		this.a = a;
		return this;
	}

	@Override
	public DefaultSuperByteBuffer color(float r, float g, float b, float a) {
		return color((int) (r * 255.0f), (int) (g * 255.0f), (int) (b * 255.0f), (int) (a * 255.0f));
	}

	@Override
	public DefaultSuperByteBuffer disableDiffuse() {
		disableDiffuse = true;
		return this;
	}

	@Override
	public DefaultSuperByteBuffer shiftUV(SpriteShiftEntry entry) {
		spriteShiftFunc = (u, v, output) -> output.accept(entry.getTargetU(u), entry.getTargetV(v));
		return this;
	}

	@Override
	public DefaultSuperByteBuffer shiftUVScrolling(SpriteShiftEntry entry, float scrollU, float scrollV) {
		spriteShiftFunc = (u, v, output) -> {
			float targetU = u - entry.getOriginal().getU0() + entry.getTarget().getU0() + scrollU;
			float targetV = v - entry.getOriginal().getV0() + entry.getTarget().getV0() + scrollV;
			output.accept(targetU, targetV);
		};
		return this;
	}

	@Override
	public DefaultSuperByteBuffer shiftUVtoSheet(SpriteShiftEntry entry, float uTarget, float vTarget, int sheetSize) {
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
	public DefaultSuperByteBuffer overlay(int overlay) {
		hasOverlay = true;
		this.overlay = overlay;
		return this;
	}

	@Override
	public DefaultSuperByteBuffer useLevelLight(BlockAndLightGetter level) {
		useWorldLight = true;
		levelWithLight = level;
		return this;
	}

	@Override
	public DefaultSuperByteBuffer useLevelLight(BlockAndLightGetter level, Matrix4f lightTransform) {
		useWorldLight = true;
		levelWithLight = level;
		this.lightTransform = lightTransform;
		return this;
	}

	@Override
	public DefaultSuperByteBuffer light(int packedLight) {
		hasCustomLight = true;
		this.packedLightCoordinates = packedLight;
		return this;
	}

	protected int vertexCount() {
		return template.limit() / formatSize;
	}

	protected int getBufferPosition(int vertexIndex) {
		return vertexIndex * formatSize;
	}

	protected float getX(int index) {
		return template.getFloat(getBufferPosition(index));
	}

	protected float getY(int index) {
		return template.getFloat(getBufferPosition(index) + 4);
	}

	protected float getZ(int index) {
		return template.getFloat(getBufferPosition(index) + 8);
	}

	protected byte getR(int index) {
		return template.get(getBufferPosition(index) + 12);
	}

	protected byte getG(int index) {
		return template.get(getBufferPosition(index) + 13);
	}

	protected byte getB(int index) {
		return template.get(getBufferPosition(index) + 14);
	}

	protected byte getA(int index) {
		return template.get(getBufferPosition(index) + 15);
	}

	protected float getU(int index) {
		return template.getFloat(getBufferPosition(index) + 16);
	}

	protected float getV(int index) {
		return template.getFloat(getBufferPosition(index) + 20);
	}

	protected int getLight(int index) {
		return template.getInt(getBufferPosition(index) + 24);
	}

	private static int getLight(BlockAndLightGetter world, Vector4f lightPos) {
		BlockPos pos = BlockPos.containing(lightPos.x(), lightPos.y(), lightPos.z());
		return WORLD_LIGHT_CACHE.computeIfAbsent(pos.asLong(), $ -> LightCoordsUtil.getLightCoords(world, pos));
	}
}
