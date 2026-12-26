package net.createmod.catnip.impl.client.render.model;

import java.util.Iterator;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.client.render.model.ShadeSeparatedBufferSource;
import net.createmod.catnip.client.render.model.ShadeSeparatedResultConsumer;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public final class BakedModelBuffererImpl {
	private static final ThreadLocal<ThreadLocalObjects> THREAD_LOCAL_OBJECTS = ThreadLocal.withInitial(ThreadLocalObjects::new);

	private BakedModelBuffererImpl() {
	}

	public static void bufferModel(BlockStateModel model, BlockPos pos, BlockAndTintGetter level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedBufferSource bufferSource) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		PoseStack ms = poseStack != null ? poseStack : objects.identityPoseStack;
		UniversalMeshEmitter emitter = objects.universalEmitter;
		Minecraft mc = Minecraft.getInstance();
		ModelBlockRenderer blockRenderer = new ModelBlockRenderer(mc.options.ambientOcclusion().get(), false, mc.getBlockColors());

		long seed = state.getSeed(pos);
		emitter.prepare(bufferSource, ms);
		blockRenderer.tesselateBlock(emitter, 0f, 0f, 0f, level, pos, state, model, seed);
		emitter.clear();
	}

	public static void bufferModel(BlockStateModel model, BlockPos pos, BlockAndTintGetter level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedResultConsumer resultConsumer) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		DefaultShadeSeparatedBufferSource bufferSource = objects.defaultBufferSource;
		bufferSource.prepare(resultConsumer);
		bufferModel(model, pos, level, state, poseStack, bufferSource);
		bufferSource.end();
	}

	public static void bufferBlocks(Iterator<BlockPos> posIterator, BlockAndTintGetter level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedBufferSource bufferSource) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		PoseStack ms = poseStack != null ? poseStack : objects.identityPoseStack;
		UniversalMeshEmitter emitter = objects.universalEmitter;
		QuadInstance fluidQuadInstance = objects.fluidQuadInstance;

		Minecraft mc = Minecraft.getInstance();
		ModelBlockRenderer blockRenderer = new ModelBlockRenderer(mc.options.ambientOcclusion().get(), true, mc.getBlockColors());
		FluidRenderer fluidRenderer = renderFluids ? new FluidRenderer(mc.getModelManager().getFluidStateModelSet()) : null;
		BlockModelLighter.enableCaching();

		while (posIterator.hasNext()) {
			BlockPos pos = posIterator.next();
			BlockState state = level.getBlockState(pos);

			if (renderFluids && fluidRenderer != null) {
				FluidState fluidState = state.getFluidState();
				if (!fluidState.isEmpty()) {
					ms.pushPose();
					ms.translate(pos.getX(), pos.getY(), pos.getZ());
					PoseStack.Pose pose = ms.last();
					fluidRenderer.tesselate(level, pos, (ChunkSectionLayer layer, float x, float y, float z, BakedQuad quad, int tintColor, int brightness, int lightCoords) -> {
						RenderType renderType = SuperRenderTypeBuffer.convertLayerToType(layer);
						VertexConsumer vc = bufferSource.getBuffer(renderType, true);
						fluidQuadInstance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
						fluidQuadInstance.setLightCoords(lightCoords);
						fluidQuadInstance.setColor(tintColor);
						vc.putBakedQuad(pose, quad, fluidQuadInstance);
					}, state, fluidState);
					ms.popPose();
				}
			}

			if (state.getRenderShape() == RenderShape.MODEL) {
				long seed = state.getSeed(pos);
				BlockStateModel model = mc.getModelManager().getBlockStateModelSet().get(state);
				ms.pushPose();
				ms.translate(pos.getX(), pos.getY(), pos.getZ());
				emitter.prepare(bufferSource, ms);
				blockRenderer.tesselateBlock(emitter, 0f, 0f, 0f, level, pos, state, model, seed);
				ms.popPose();
			}
		}

		BlockModelLighter.clearCache();
		emitter.clear();
	}

	public static void bufferBlocks(Iterator<BlockPos> posIterator, BlockAndTintGetter level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedResultConsumer resultConsumer) {
		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		DefaultShadeSeparatedBufferSource bufferSource = objects.defaultBufferSource;
		bufferSource.prepare(resultConsumer);
		bufferBlocks(posIterator, level, poseStack, renderFluids, bufferSource);
		bufferSource.end();
	}

	private static class ThreadLocalObjects {
		public final PoseStack identityPoseStack = new PoseStack();
		public final DefaultShadeSeparatedBufferSource defaultBufferSource = new DefaultShadeSeparatedBufferSource();
		public final UniversalMeshEmitter universalEmitter = new UniversalMeshEmitter();
		public final QuadInstance fluidQuadInstance = new QuadInstance();
	}
}
