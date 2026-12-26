package net.createmod.catnip.impl.client.render.model;

import org.jetbrains.annotations.UnknownNullability;

import com.mojang.blaze3d.vertex.VertexConsumer;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.createmod.catnip.client.render.model.ShadeSeparatedBufferSource;
import net.createmod.catnip.client.render.model.ShadeSeparatedResultConsumer;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;

public class DefaultShadeSeparatedBufferSource implements ShadeSeparatedBufferSource {
	private final Reference2ReferenceMap<RenderType, MeshEmitter> emitterMap = new Reference2ReferenceOpenHashMap<>();
	@UnknownNullability
	private ShadeSeparatedResultConsumer resultConsumer;

	public DefaultShadeSeparatedBufferSource() {
		for (ChunkSectionLayer layer : ChunkSectionLayer.values()) {
			RenderType renderType = SuperRenderTypeBuffer.convertLayerToType(layer);
			emitterMap.put(renderType, new MeshEmitter(renderType, layer.bufferSize()));
		}
	}

	public void prepare(ShadeSeparatedResultConsumer resultConsumer) {
		this.resultConsumer = resultConsumer;
		for (MeshEmitter emitter : emitterMap.values()) {
			emitter.prepare(resultConsumer);
		}
	}

	public void end() {
		for (MeshEmitter emitter : emitterMap.values()) {
			emitter.end();
		}
		this.resultConsumer = null;
	}

	@Override
	public VertexConsumer getBuffer(RenderType chunkRenderType, boolean shade) {
		MeshEmitter emitter = emitterMap.get(chunkRenderType);
		if (emitter == null) {
			emitter = new MeshEmitter(chunkRenderType, RenderType.TRANSIENT_BUFFER_SIZE);
			emitter.prepare(resultConsumer);
			emitterMap.put(chunkRenderType, emitter);
		}
		return emitter.getBuffer(shade);
	}
}
