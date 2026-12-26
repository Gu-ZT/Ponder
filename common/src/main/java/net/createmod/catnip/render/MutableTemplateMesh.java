package net.createmod.catnip.render;

import java.nio.ByteBuffer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;

public class MutableTemplateMesh extends TemplateMesh {
	public MutableTemplateMesh() {
		this(0);
	}

	public MutableTemplateMesh(int vertexCount) {
		super(vertexCount);
	}

	public MutableTemplateMesh(TemplateMesh template) {
		super(0);
		copyFrom(0, template);
	}

	public MutableTemplateMesh(MeshData data) {
		super(0);
		copyFrom(0, data);
	}

	public void ensureCapacity(int vertexCount) {
		if (vertexCount > data.length / INT_STRIDE) {
			int[] newData = new int[vertexCount * INT_STRIDE];
			System.arraycopy(data, 0, newData, 0, data.length);
			data = newData;
		}
	}

	public void copyFrom(int index, TemplateMesh template) {
		if (index < 0 || index > vertexCount) {
			throw new IllegalArgumentException();
		}
		ensureCapacity(index + template.vertexCount);
		vertexCount = index + template.vertexCount;
		System.arraycopy(template.data, 0, data, index * INT_STRIDE, template.vertexCount * INT_STRIDE);
	}

	public void copyFrom(int srcIndex, int dstIndex, int vertexCount, ByteBuffer vertexBuffer, int stride) {
		if (dstIndex < 0 || dstIndex > this.vertexCount) {
			throw new IllegalArgumentException();
		}
		ensureCapacity(dstIndex + vertexCount);
		this.vertexCount = dstIndex + vertexCount;

		for (int i = 0; i < vertexCount; i++) {
			int base = srcIndex + i * stride;
			x(dstIndex + i, vertexBuffer.getFloat(base));
			y(dstIndex + i, vertexBuffer.getFloat(base + 4));
			z(dstIndex + i, vertexBuffer.getFloat(base + 8));
			color(dstIndex + i, vertexBuffer.getInt(base + 12));
			u(dstIndex + i, vertexBuffer.getFloat(base + 16));
			v(dstIndex + i, vertexBuffer.getFloat(base + 20));
			light(dstIndex + i, vertexBuffer.getInt(base + 24));
		}
	}

	public void copyFrom(int index, MeshData data) {
		copyFrom(index, data, DefaultVertexFormat.BLOCK.getVertexSize());
	}

	public void copyFrom(int index, MeshData data, int stride) {
		int count = data.drawState().vertexCount();
		ByteBuffer vertexBuffer = data.vertexBuffer();
		copyFrom(0, index, count, vertexBuffer, stride);
	}

	public void x(int index, float x) {
		data[index * INT_STRIDE + X_OFFSET] = Float.floatToRawIntBits(x);
	}

	public void y(int index, float y) {
		data[index * INT_STRIDE + Y_OFFSET] = Float.floatToRawIntBits(y);
	}

	public void z(int index, float z) {
		data[index * INT_STRIDE + Z_OFFSET] = Float.floatToRawIntBits(z);
	}

	public void color(int index, int color) {
		data[index * INT_STRIDE + COLOR_OFFSET] = color;
	}

	public void u(int index, float u) {
		data[index * INT_STRIDE + U_OFFSET] = Float.floatToRawIntBits(u);
	}

	public void v(int index, float v) {
		data[index * INT_STRIDE + V_OFFSET] = Float.floatToRawIntBits(v);
	}

	public void light(int index, int light) {
		data[index * INT_STRIDE + LIGHT_OFFSET] = light;
	}

	public TemplateMesh toImmutable() {
		int[] newData = new int[vertexCount * INT_STRIDE];
		System.arraycopy(data, 0, newData, 0, newData.length);
		return new TemplateMesh(newData);
	}

	public void clear() {
		vertexCount = 0;
	}
}
