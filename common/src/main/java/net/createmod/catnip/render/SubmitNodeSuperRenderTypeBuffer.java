package net.createmod.catnip.render;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;

/**
 * A {@link SuperRenderTypeBuffer} implementation backed by a {@link SubmitNodeCollector}
 * so legacy vertex-consumer callers (such as {@link net.createmod.catnip.outliner.Outliner})
 * submit cleanly into MC 26.4.1's Vulkan/OpenGL {@link net.minecraft.client.gui.render.pip.PictureInPictureRenderer}
 * and feature rendering passes without raw GL calls.
 */
public class SubmitNodeSuperRenderTypeBuffer implements SuperRenderTypeBuffer {
	private static final PoseStack IDENTITY_POSE = new PoseStack();

	private final SubmitNodeCollector collector;
	private final Phase early = new Phase();
	private final Phase middle = new Phase();
	private final Phase late = new Phase();

	public SubmitNodeSuperRenderTypeBuffer(SubmitNodeCollector collector) {
		this.collector = collector;
	}

	public SubmitNodeCollector getCollector() {
		return collector;
	}

	@Override
	public VertexConsumer getEarlyBuffer(RenderType type) {
		return early.getBuffer(type);
	}

	@Override
	public VertexConsumer getBuffer(RenderType type) {
		return middle.getBuffer(type);
	}

	@Override
	public VertexConsumer getLateBuffer(RenderType type) {
		return late.getBuffer(type);
	}

	@Override
	public void draw() {
		early.flushAll(collector);
		middle.flushAll(collector);
		late.flushAll(collector);
	}

	@Override
	public void draw(RenderType type) {
		early.flush(collector, type);
		middle.flush(collector, type);
		late.flush(collector, type);
	}

	private static final class Phase {
		private final Map<RenderType, RecordingVertexConsumer> buffers = new LinkedHashMap<>();

		VertexConsumer getBuffer(RenderType type) {
			return buffers.computeIfAbsent(type, $ -> new RecordingVertexConsumer());
		}

		void flush(SubmitNodeCollector collector, RenderType type) {
			RecordingVertexConsumer recorder = buffers.remove(type);
			if (recorder != null) {
				recorder.submit(collector, type);
			}
		}

		void flushAll(SubmitNodeCollector collector) {
			if (buffers.isEmpty()) {
				return;
			}
			for (Map.Entry<RenderType, RecordingVertexConsumer> entry : List.copyOf(buffers.entrySet())) {
				entry.getValue().submit(collector, entry.getKey());
			}
			buffers.clear();
		}
	}

	private static final class RecordingVertexConsumer implements VertexConsumer {
		private final List<Vertex> vertices = new ArrayList<>();
		private Vertex current;

		private void finishCurrent() {
			if (current != null) {
				vertices.add(current);
				current = null;
			}
		}

		void submit(SubmitNodeCollector collector, RenderType renderType) {
			finishCurrent();
			if (vertices.isEmpty()) {
				return;
			}
			final List<Vertex> snapshot = List.copyOf(vertices);
			vertices.clear();
			collector.submitCustomGeometry(IDENTITY_POSE, renderType, (pose, consumer) -> {
				for (Vertex v : snapshot) {
					consumer.addVertex(v.x, v.y, v.z)
						.setColor(v.color)
						.setUv(v.u, v.v)
						.setOverlay(v.overlay)
						.setLight(v.light)
						.setNormal(v.nx, v.ny, v.nz)
						.setLineWidth(v.lineWidth);
					if (v.hasUv3) {
						consumer.setUv3(v.u3, v.v3);
					}
				}
			});
		}

		@Override
		public VertexConsumer addVertex(float x, float y, float z) {
			finishCurrent();
			current = new Vertex(x, y, z);
			return this;
		}

		@Override
		public VertexConsumer setColor(int r, int g, int b, int a) {
			if (current != null) {
				current.color = ARGB.color(a, r, g, b);
			}
			return this;
		}

		@Override
		public VertexConsumer setColor(int color) {
			if (current != null) {
				current.color = color;
			}
			return this;
		}

		@Override
		public VertexConsumer setUv(float u, float v) {
			if (current != null) {
				current.u = u;
				current.v = v;
			}
			return this;
		}

		@Override
		public VertexConsumer setUv1(int u, int v) {
			if (current != null) {
				current.overlay = (u & 0xFFFF) | ((v & 0xFFFF) << 16);
			}
			return this;
		}

		@Override
		public VertexConsumer setUv2(int u, int v) {
			if (current != null) {
				current.light = (u & 0xFFFF) | ((v & 0xFFFF) << 16);
			}
			return this;
		}

		@Override
		public VertexConsumer setUv3(float u, float v) {
			if (current != null) {
				current.hasUv3 = true;
				current.u3 = u;
				current.v3 = v;
			}
			return this;
		}

		@Override
		public VertexConsumer setNormal(float x, float y, float z) {
			if (current != null) {
				current.nx = x;
				current.ny = y;
				current.nz = z;
			}
			return this;
		}

		@Override
		public VertexConsumer setLineWidth(float width) {
			if (current != null) {
				current.lineWidth = width;
			}
			return this;
		}

		private static final class Vertex {
			final float x;
			final float y;
			final float z;
			int color = 0xFFFFFFFF;
			float u;
			float v;
			int overlay = OverlayTexture.NO_OVERLAY;
			int light = LightCoordsUtil.FULL_BRIGHT;
			boolean hasUv3;
			float u3;
			float v3;
			float nx;
			float ny = 1f;
			float nz;
			float lineWidth = 1f;

			Vertex(float x, float y, float z) {
				this.x = x;
				this.y = y;
				this.z = z;
			}
		}
	}
}
