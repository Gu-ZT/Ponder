package net.createmod.catnip.render;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class SuperBufferFactory {
	private static final ThreadLocal<ThreadLocalObjects> THREAD_LOCAL_OBJECTS = ThreadLocal.withInitial(ThreadLocalObjects::new);
	private static final BlockModelLighter LIGHTER = new BlockModelLighter();

	private static SuperBufferFactory instance = new SuperBufferFactory();

	public static SuperBufferFactory getInstance() {
		return instance;
	}

	public static void setInstance(SuperBufferFactory factory) {
		instance = factory;
	}

	public SuperByteBuffer create(MeshData data) {
		return new ShadeSeparatingSuperByteBuffer(new MutableTemplateMesh(data).toImmutable());
	}

	public SuperByteBuffer createForBlock(BlockState renderedState) {
		return createForBlock(
			Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(renderedState),
			renderedState
		);
	}

	public SuperByteBuffer createForBlock(@Nullable BlockStateModel model, BlockState referenceState) {
		return createForBlock(model, referenceState, new PoseStack());
	}

	public SuperByteBuffer createForBlock(@Nullable BlockStateModel model, BlockState state, @Nullable PoseStack poseStack) {
		if (model == null) {
			return new ShadeSeparatingSuperByteBuffer(new TemplateMesh(0));
		}

		ThreadLocalObjects objects = THREAD_LOCAL_OBJECTS.get();
		ShadedBlockSbbBuilder builder = objects.sbbBuilder;
		PoseStack ms = poseStack != null ? poseStack : objects.identityPoseStack;
		BlockAndTintGetter level = BlockAndTintGetter.EMPTY;

		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(RandomSource.create(state.getSeed(BlockPos.ZERO)), parts);

		builder.begin();
		QuadInstance instance = objects.quadInstance;
		instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
		instance.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
		instance.setColor(0xFFFFFFFF);

		PoseStack.Pose pose = ms.last();
		for (Direction dir : Direction.values()) {
			for (BlockStateModelPart part : parts) {
				for (BakedQuad quad : part.getQuads(dir)) {
					LIGHTER.prepareQuadFlat(level, state, BlockPos.ZERO, 0, quad, instance);
					builder.putBakedQuad(pose, quad, instance);
				}
			}
		}
		for (BlockStateModelPart part : parts) {
			for (BakedQuad quad : part.getQuads(null)) {
				LIGHTER.prepareQuadFlat(level, state, BlockPos.ZERO, 0, quad, instance);
				builder.putBakedQuad(pose, quad, instance);
			}
		}

		return builder.end();
	}

	private static class ThreadLocalObjects {
		public final PoseStack identityPoseStack = new PoseStack();
		public final ShadedBlockSbbBuilder sbbBuilder = ShadedBlockSbbBuilder.create();
		public final QuadInstance quadInstance = new QuadInstance();
	}
}
