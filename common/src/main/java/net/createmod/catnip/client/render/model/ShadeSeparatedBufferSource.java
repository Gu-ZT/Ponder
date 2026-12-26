package net.createmod.catnip.client.render.model;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;

@FunctionalInterface
public interface ShadeSeparatedBufferSource {
	VertexConsumer getBuffer(RenderType chunkRenderType, boolean shade);

	default VertexConsumer getBuffer(ChunkSectionLayer layer, boolean shade) {
		return getBuffer(SuperRenderTypeBuffer.convertLayerToType(layer), shade);
	}
}
