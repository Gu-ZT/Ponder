package net.createmod.catnip.render;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.rendertype.RenderType;

public class DefaultSuperRenderTypeBuffer implements SuperRenderTypeBuffer {
	private static final DefaultSuperRenderTypeBuffer INSTANCE = new DefaultSuperRenderTypeBuffer();

	public static DefaultSuperRenderTypeBuffer getInstance() {
		return INSTANCE;
	}

	protected final SuperRenderTypeBufferPhase earlyBuffer;
	protected final SuperRenderTypeBufferPhase defaultBuffer;
	protected final SuperRenderTypeBufferPhase lateBuffer;

	public DefaultSuperRenderTypeBuffer() {
		this.earlyBuffer = new SuperRenderTypeBufferPhase();
		this.defaultBuffer = new SuperRenderTypeBufferPhase();
		this.lateBuffer = new SuperRenderTypeBufferPhase();
	}

	@Override
	public VertexConsumer getEarlyBuffer(RenderType type) {
		return earlyBuffer.getBuffer(type);
	}

	@Override
	public VertexConsumer getBuffer(RenderType type) {
		return defaultBuffer.getBuffer(type);
	}

	@Override
	public VertexConsumer getLateBuffer(RenderType type) {
		return lateBuffer.getBuffer(type);
	}

	@Override
	public void draw() {
		earlyBuffer.endAll();
		defaultBuffer.endAll();
		lateBuffer.endAll();
	}

	@Override
	public void draw(RenderType type) {
		earlyBuffer.end(type);
		defaultBuffer.end(type);
		lateBuffer.end(type);
	}

	public static class SuperRenderTypeBufferPhase {
		private final Map<RenderType, ByteBufferBuilder> byteBuffers = new LinkedHashMap<>();
		private final Map<RenderType, BufferBuilder> activeBuilders = new LinkedHashMap<>();

		public VertexConsumer getBuffer(RenderType type) {
			return activeBuilders.computeIfAbsent(type, rt -> {
				ByteBufferBuilder bbb = byteBuffers.computeIfAbsent(rt, $ -> new ByteBufferBuilder(RenderType.TRANSIENT_BUFFER_SIZE));
				return new BufferBuilder(bbb, rt.primitiveTopology(), rt.format());
			});
		}

		public void end(RenderType type) {
			BufferBuilder builder = activeBuilders.remove(type);
			if (builder != null) {
				MeshData data = builder.build();
				if (data != null) {
					data.close();
				}
			}
		}

		public void endAll() {
			for (RenderType type : List.copyOf(activeBuilders.keySet())) {
				end(type);
			}
		}
	}
}
