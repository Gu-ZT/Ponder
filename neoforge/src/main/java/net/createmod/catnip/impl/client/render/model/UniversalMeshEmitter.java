package net.createmod.catnip.impl.client.render.model;

import org.jetbrains.annotations.UnknownNullability;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.client.render.model.ShadeSeparatedBufferSource;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;

class UniversalMeshEmitter implements BlockQuadOutput {
	@UnknownNullability
	private ShadeSeparatedBufferSource bufferSource;
	@UnknownNullability
	private PoseStack poseStack;

	public void prepare(ShadeSeparatedBufferSource bufferSource, PoseStack poseStack) {
		this.bufferSource = bufferSource;
		this.poseStack = poseStack;
	}

	public void clear() {
		this.bufferSource = null;
		this.poseStack = null;
	}

	@Override
	public void put(float x, float y, float z, BakedQuad quad, QuadInstance instance) {
		RenderType layer = SuperRenderTypeBuffer.convertLayerToType(quad.materialInfo().layer());
		boolean shaded = quad.materialInfo().ambientOcclusion();
		VertexConsumer buffer = bufferSource.getBuffer(layer, shaded);
		if (x != 0f || y != 0f || z != 0f) {
			poseStack.pushPose();
			poseStack.translate(x, y, z);
			buffer.putBakedQuad(poseStack.last(), quad, instance);
			poseStack.popPose();
		} else {
			buffer.putBakedQuad(poseStack.last(), quad, instance);
		}
	}
}
