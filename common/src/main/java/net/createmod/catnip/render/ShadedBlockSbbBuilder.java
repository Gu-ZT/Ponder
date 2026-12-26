package net.createmod.catnip.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.resources.model.geometry.BakedQuad;

public class ShadedBlockSbbBuilder implements VertexConsumer {
	protected final ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(512);
	protected BufferBuilder bufferBuilder;
	protected final IntList shadeSwapVertices = new IntArrayList();
	protected boolean currentShade;
	protected boolean invertFakeNormal;
	protected int vertexCount;

	public static ShadedBlockSbbBuilder create() {
		return new ShadedBlockSbbBuilder();
	}

	public static ShadedBlockSbbBuilder createForPonder() {
		ShadedBlockSbbBuilder builder = new ShadedBlockSbbBuilder();
		builder.invertFakeNormal = true;
		return builder;
	}

	public void begin() {
		bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.BLOCK);
		shadeSwapVertices.clear();
		currentShade = true;
		vertexCount = 0;
	}

	public SuperByteBuffer end() {
		MeshData data = bufferBuilder.build();
		TemplateMesh mesh;

		if (data != null) {
			mesh = new MutableTemplateMesh(data).toImmutable();
			data.close();
		} else {
			mesh = new TemplateMesh(0);
		}

		return new ShadeSeparatingSuperByteBuffer(mesh, shadeSwapVertices.toIntArray(), invertFakeNormal);
	}

	public BufferBuilder unwrap(boolean shade) {
		prepareForGeometry(shade);
		return bufferBuilder;
	}

	protected void prepareForGeometry(boolean shade) {
		if (shade != currentShade) {
			shadeSwapVertices.add(vertexCount);
			currentShade = shade;
		}
	}

	protected void prepareForGeometry(BakedQuad quad) {
		prepareForGeometry(quad.materialInfo().ambientOcclusion());
	}

	@Override
	public void putBakedQuad(Pose pose, BakedQuad quad, QuadInstance instance) {
		this.prepareForGeometry(quad);
		this.bufferBuilder.putBakedQuad(pose, quad, instance);
		this.vertexCount += 4;
	}

	@Override
	public VertexConsumer addVertex(float x, float y, float z) {
		this.vertexCount++;
		return this.bufferBuilder.addVertex(x, y, z);
	}

	@Override
	public VertexConsumer setColor(int red, int green, int blue, int alpha) {
		return this.bufferBuilder.setColor(red, green, blue, alpha);
	}

	@Override
	public VertexConsumer setColor(int color) {
		return this.bufferBuilder.setColor(color);
	}

	@Override
	public VertexConsumer setUv(float u, float v) {
		return this.bufferBuilder.setUv(u, v);
	}

	@Override
	public VertexConsumer setUv1(int u, int v) {
		return this.bufferBuilder.setUv1(u, v);
	}

	@Override
	public VertexConsumer setUv2(int u, int v) {
		return this.bufferBuilder.setUv2(u, v);
	}

	@Override
	public VertexConsumer setUv3(float u, float v) {
		return this.bufferBuilder.setUv3(u, v);
	}

	@Override
	public VertexConsumer setNormal(float x, float y, float z) {
		return this.bufferBuilder.setNormal(x, y, z);
	}

	@Override
	public VertexConsumer setLineWidth(float width) {
		return this.bufferBuilder.setLineWidth(width);
	}
}
