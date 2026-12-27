package net.createmod.catnip.gui.element;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.math.Axis;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.ponder.Ponder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

/**
 * Vulkan/OpenGL-safe {@link PictureInPictureRenderer} backing {@link GuiGameElement}
 * 3D block, fluid, block-entity, and {@link dev.engine_room.flywheel.lib.model.baked.PartialModel} rendering.
 */
public class GuiGameElementPipRenderer extends PictureInPictureRenderer<GuiGameElementRenderState> {

	public GuiGameElementPipRenderer() {
		super();
	}

	@Override
	public Class<GuiGameElementRenderState> getRenderStateClass() {
		return GuiGameElementRenderState.class;
	}

	@Override
	protected String getTextureLabel() {
		return "catnip:gui_game_element";
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	protected void renderToTexture(GuiGameElementRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		Minecraft mc = Minecraft.getInstance();
		int guiScale = Math.max(1, state.guiScale());

		BlockState blockState = state.blockState() != null ? state.blockState() : Blocks.AIR.defaultBlockState();
		if (state.customLighting() != null) {
			state.customLighting().apply();
		} else if (blockState.getBlock() instanceof BaseFireBlock) {
			mc.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_FLAT);
		} else {
			mc.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
		}

		poseStack.pushPose();
		poseStack.setIdentity();

		poseStack.translate((state.originX() - state.x0()) * guiScale, (state.originY() - state.y0()) * guiScale, 200.0f);
		float s = state.renderScale() * guiScale;
		poseStack.scale(s, s, s);
		poseStack.translate(state.xLocal(), state.yLocal(), state.zLocal());
		UIRenderHelper.flipForGuiRender(poseStack);
		poseStack.translate(state.rotOffsetX(), state.rotOffsetY(), state.rotOffsetZ());
		poseStack.rotateDegrees(Axis.ZP, state.zRot());
		poseStack.rotateDegrees(Axis.XP, state.xRot());
		poseStack.rotateDegrees(Axis.YP, state.yRot());
		poseStack.translate(-state.rotOffsetX(), -state.rotOffsetY(), -state.rotOffsetZ());

		int tintRgb = state.color();
		int tintArgb = ARGB.color(255, (tintRgb >> 16) & 0xFF, (tintRgb >> 8) & 0xFF, tintRgb & 0xFF);
		SingleBlockGetter singleLevel = new SingleBlockGetter(blockState, state.blockEntity());

		if (state.partialModel() != null) {
			BlockStateModel partial = state.partialModel().get();
			if (partial != null) {
				submitBlockStateModel(collector, poseStack, partial, blockState, singleLevel, tintArgb);
			}
		} else {
			if (blockState.getRenderShape() == RenderShape.MODEL && !blockState.isAir()) {
				BlockStateModel model = mc.getModelManager().getBlockStateModelSet().get(blockState);
				submitBlockStateModel(collector, poseStack, model, blockState, singleLevel, tintArgb);
			}

			FluidState fluidState = blockState.getFluidState();
			if (!fluidState.isEmpty()) {
				FluidRenderer fluidRenderer = new FluidRenderer(mc.getModelManager().getFluidStateModelSet());
				fluidRenderer.tesselate(singleLevel, BlockPos.ZERO, (layer, x, y, z, quad, tintColor, brightness, lightCoords) -> {
					QuadInstance copy = new QuadInstance();
					copy.setOverlayCoords(OverlayTexture.NO_OVERLAY);
					copy.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
					copy.setColor(ARGB.multiply(tintColor, tintArgb));
					copy.setBrightness((short) Math.clamp(brightness, 0, 255));
					RenderType rt = layer == ChunkSectionLayer.TRANSLUCENT
						? Sheets.translucentBlockItemSheet()
						: Sheets.cutoutBlockItemSheet();
					if (x != 0f || y != 0f || z != 0f) {
						poseStack.pushPose();
						poseStack.translate(x, y, z);
						collector.submitCustomGeometry(poseStack, rt, (pose, consumer) -> consumer.putBakedQuad(pose, quad, copy));
						poseStack.popPose();
					} else {
						collector.submitCustomGeometry(poseStack, rt, (pose, consumer) -> consumer.putBakedQuad(pose, quad, copy));
					}
				}, blockState, fluidState);
			}

			BlockEntity blockEntity = state.blockEntity();
			if (blockEntity != null) {
				BlockEntityRenderer renderer = mc.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
				if (renderer != null) {
					BlockState prevState = blockEntity.getBlockState();
					try {
						blockEntity.setBlockState(blockState);
						BlockEntityRenderState renderState = renderer.createRenderState();
						renderer.extractRenderState(blockEntity, renderState, AnimationTickHolder.getPartialTicksUI(), Vec3.ZERO, null);
						CameraRenderState cameraRenderState = new CameraRenderState();
						renderer.submit(renderState, poseStack, collector, cameraRenderState);
					} catch (Exception e) {
						Ponder.LOGGER.debug("Failed to render BlockEntity {} in GuiGameElement", blockEntity.getType(), e);
					} finally {
						blockEntity.setBlockState(prevState);
					}
				}
			}
		}

		poseStack.popPose();
		mc.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
	}

	private static void submitBlockStateModel(
		SubmitNodeCollector collector,
		PoseStack poseStack,
		BlockStateModel model,
		BlockState state,
		BlockAndTintGetter level,
		int tintArgb
	) {
		Minecraft mc = Minecraft.getInstance();
		ModelBlockRenderer blockRenderer = new ModelBlockRenderer(false, true, mc.getBlockColors());
		long seed = state.isAir() ? 42L : state.getSeed(BlockPos.ZERO);

		if (state.isAir()) {
			List<BlockStateModelPart> parts = new ArrayList<>();
			model.collectParts(RandomSource.create(seed), parts);
			for (BlockStateModelPart part : parts) {
				for (Direction dir : Direction.values()) {
					for (BakedQuad quad : part.getQuads(dir)) {
						submitQuad(collector, poseStack, quad, tintArgb, null);
					}
				}
				for (BakedQuad quad : part.getQuads(null)) {
					submitQuad(collector, poseStack, quad, tintArgb, null);
				}
			}
			return;
		}

		blockRenderer.tesselateBlock((x, y, z, quad, instance) -> {
			if (x != 0f || y != 0f || z != 0f) {
				poseStack.pushPose();
				poseStack.translate(x, y, z);
				submitQuad(collector, poseStack, quad, tintArgb, instance);
				poseStack.popPose();
			} else {
				submitQuad(collector, poseStack, quad, tintArgb, instance);
			}
		}, 0f, 0f, 0f, level, BlockPos.ZERO, state, model, seed);
	}

	private static void submitQuad(
		SubmitNodeCollector collector,
		PoseStack poseStack,
		BakedQuad quad,
		int tintArgb,
		@Nullable QuadInstance source
	) {
		QuadInstance copy = new QuadInstance();
		copy.setOverlayCoords(OverlayTexture.NO_OVERLAY);
		if (source != null) {
			copy.setColor(ARGB.multiply(source.getColor(), tintArgb));
			for (int i = 0; i < 4; i++) {
				copy.setBrightness(i, source.getBrightness(i));
				copy.setLightCoords(i, LightCoordsUtil.FULL_BRIGHT);
			}
		} else {
			copy.setColor(tintArgb);
			copy.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
		}
		RenderType renderType = quad.materialInfo().itemRenderType();
		collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> consumer.putBakedQuad(pose, quad, copy));
	}

	private static final class SingleBlockGetter implements BlockAndTintGetter {
		private final BlockState state;
		@Nullable
		private final BlockEntity blockEntity;

		private SingleBlockGetter(BlockState state, @Nullable BlockEntity blockEntity) {
			this.state = state;
			this.blockEntity = blockEntity;
		}

		@Override
		public BlockState getBlockState(BlockPos pos) {
			return pos.equals(BlockPos.ZERO) ? state : Blocks.AIR.defaultBlockState();
		}

		@Override
		public FluidState getFluidState(BlockPos pos) {
			return pos.equals(BlockPos.ZERO) ? state.getFluidState() : Fluids.EMPTY.defaultFluidState();
		}

		@Override
		public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
			return pos.equals(BlockPos.ZERO) ? blockEntity : null;
		}

		@Override
		public LevelLightEngine getLightEngine() {
			return BlockAndTintGetter.EMPTY.getLightEngine();
		}

		@Override
		public int getBrightness(LightLayer lightLayer, BlockPos pos) {
			return 15;
		}

		@Override
		public int getRawBrightness(BlockPos pos, int amount) {
			return 15;
		}

		@Override
		public CardinalLighting cardinalLighting() {
			return CardinalLighting.DEFAULT;
		}

		@Override
		public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
			return 0xFFFFFFFF;
		}

		@Override
		public int getHeight() {
			return 16;
		}

		@Override
		public int getMinY() {
			return 0;
		}
	}
}
