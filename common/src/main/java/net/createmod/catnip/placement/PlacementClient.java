package net.createmod.catnip.placement;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Constants;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.createmod.ponder.config.CClient;
import net.createmod.ponder.enums.PonderConfig;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class PlacementClient {

	static final LerpedFloat angle = LerpedFloat.angular()
		.chase(0, 0.25f, LerpedFloat.Chaser.EXP);
	@Nullable
	static BlockPos target = null;
	@Nullable
	static BlockPos lastTarget = null;
	static int animationTick = 0;

	public static void tick() {
		setTarget(null);
		checkHelpers();

		if (target == null) {
			if (animationTick > 0)
				animationTick = Math.max(animationTick - 2, 0);

			return;
		}

		if (animationTick < 10)
			animationTick++;
	}

	private static void checkHelpers() {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel world = mc.level;

		if (world == null || !(mc.hitResult instanceof BlockHitResult ray) || mc.player == null)
			return;

		if (mc.player.isShiftKeyDown())
			return;

		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack heldItem = mc.player.getItemInHand(hand);

			List<IPlacementHelper> filteredForHeldItem = new ArrayList<>();
			for (IPlacementHelper helper : PlacementHelpers.getHelpersView()) {
				if (helper.matchesItem(heldItem))
					filteredForHeldItem.add(helper);
			}

			if (filteredForHeldItem.isEmpty())
				continue;

			BlockPos pos = ray.getBlockPos();
			BlockState state = world.getBlockState(pos);

			List<IPlacementHelper> filteredForState = new ArrayList<>();
			for (IPlacementHelper helper : filteredForHeldItem) {
				if (helper.matchesState(state))
					filteredForState.add(helper);
			}

			if (filteredForState.isEmpty())
				continue;

			boolean atLeastOneMatch = false;
			for (IPlacementHelper h : filteredForState) {
				PlacementOffset offset = h.getOffset(mc.player, world, state, pos, ray, heldItem);

				if (offset.isSuccessful()) {
					h.renderAt(pos, state, ray, offset);
					setTarget(offset.getBlockPos());
					atLeastOneMatch = true;
					break;
				}
			}

			if (atLeastOneMatch)
				return;
		}
	}

	static void setTarget(@Nullable BlockPos target) {
		PlacementClient.target = target;

		if (target == null)
			return;

		if (lastTarget == null || !lastTarget.equals(target))
			lastTarget = target;
	}

	public static void onRenderCrosshairOverlay(GuiGraphicsExtractor graphics, float partialTicks) {
		Minecraft mc = Minecraft.getInstance();
		Player player = mc.player;

		if (player != null && animationTick > 0 && lastTarget != null) {
			float screenY = graphics.guiHeight() / 2f;
			float screenX = graphics.guiWidth() / 2f;
			float progress = getCurrentAlpha();

			drawDirectionIndicator(graphics, partialTicks, screenX, screenY, progress);
		}
	}

	public static void renderCrosshairOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		onRenderCrosshairOverlay(graphics, deltaTracker.getGameTimeDeltaPartialTick(true));
	}

	public static float getCurrentAlpha() {
		return Math.min(animationTick / 10f, 1f);
	}

	private static void drawDirectionIndicator(GuiGraphicsExtractor graphics, float partialTicks, float centerX, float centerY,
											   float progress) {
		if (lastTarget == null)
			return;
		float a = progress * progress;

		Vec3 projTarget = VecHelper.projectToPlayerView(VecHelper.getCenterOf(lastTarget), partialTicks);

		Vec3 targetVec = new Vec3(projTarget.x, projTarget.y, 0);
		if (projTarget.z > 0)
			targetVec = targetVec.reverse();

		Vec3 norm = targetVec.normalize();
		Vec3 ref = new Vec3(0, 1, 0);
		float targetAngle = AngleHelper.deg(-Math.acos(Math.clamp(norm.dot(ref), -1.0, 1.0)));

		if (norm.x < 0)
			targetAngle = 360 - targetAngle;

		if (animationTick < 10)
			angle.setValue(targetAngle);

		angle.chase(targetAngle, .25f, LerpedFloat.Chaser.EXP);
		angle.tickChaser();

		float snapSize = 22.5f;
		float snappedAngle = (snapSize * Math.round(angle.getValue(0f) / snapSize)) % 360f;
		float length = 5.0f;

		CClient.PlacementIndicatorSetting mode = PonderConfig.client().placementIndicator.get();
		if (mode == CClient.PlacementIndicatorSetting.NONE)
			return;

		if (mode == CClient.PlacementIndicatorSetting.TRIANGLE) {
			fadedArrow(graphics, centerX, centerY, 0.85f, 0.85f, 0.85f, a, length);
		} else {
			textured(graphics, centerX, centerY, a, snappedAngle);
		}
	}

	private static void fadedArrow(GuiGraphicsExtractor graphics, float centerX, float centerY,
								   float r, float g, float b, float a, float length) {
		Matrix3x2fStack poseStack = graphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(centerX, centerY);
		poseStack.rotate(angle.getValue(0f) * Constants.DEG_TO_RAD);
		float scale = PonderConfig.client().indicatorScale.get().floatValue();
		poseStack.scale(scale, scale);

		int tipColor = ARGB.color(
			Math.clamp(Math.round(a * 255f), 0, 255),
			Math.clamp(Math.round(r * 255f), 0, 255),
			Math.clamp(Math.round(g * 255f), 0, 255),
			Math.clamp(Math.round(b * 255f), 0, 255)
		);
		int edgeColor = tipColor & 0x00FFFFFF;
		graphics.submitGuiElementRenderState(new FadedArrowRenderState(
			new Matrix3x2f(poseStack),
			length,
			tipColor,
			edgeColor,
			graphics.peekScissorStack()
		));

		poseStack.popMatrix();
	}

	private record FadedArrowRenderState(
		Matrix3x2f pose,
		float length,
		int tipColor,
		int edgeColor,
		@Nullable ScreenRectangle scissorArea,
		@Nullable ScreenRectangle bounds
	) implements GuiElementRenderState {
		private static final float[] ARC_X = {-9f, -6f, -3f, 0f, 3f, 6f, 9f};
		private static final float[] ARC_Y = {-3f, -6f, -8f, -8.5f, -8f, -6f, -3f};

		FadedArrowRenderState(Matrix3x2f pose, float length, int tipColor, int edgeColor, @Nullable ScreenRectangle scissorArea) {
			this(pose, length, tipColor, edgeColor, scissorArea, computeBounds(pose, length, scissorArea));
		}

		private static @Nullable ScreenRectangle computeBounds(Matrix3x2f pose, float length, @Nullable ScreenRectangle scissorArea) {
			int minY = Mth.floor(-(10f + length));
			ScreenRectangle rect = new ScreenRectangle(-10, minY, 20, Math.max(1, -2 - minY)).transformMaxBounds(pose);
			return scissorArea != null ? scissorArea.intersection(rect) : rect;
		}

		@Override
		public GuiPipeline pipeline() {
			return GuiPipeline.DEFAULT;
		}

		@Override
		public TextureSetup textureSetup() {
			return TextureSetup.noTexture();
		}

		@Override
		public void buildVertices(VertexConsumer consumer) {
			float tipY = -(10f + length);
			for (int i = 0; i < ARC_X.length - 1; i++) {
				consumer.addVertexWith2DPose(pose, 0f, tipY).setColor(tipColor);
				consumer.addVertexWith2DPose(pose, 0f, tipY).setColor(tipColor);
				consumer.addVertexWith2DPose(pose, ARC_X[i], ARC_Y[i]).setColor(edgeColor);
				consumer.addVertexWith2DPose(pose, ARC_X[i + 1], ARC_Y[i + 1]).setColor(edgeColor);
			}
		}
	}

	public static void textured(GuiGraphicsExtractor graphics, float centerX, float centerY, float alpha, float snappedAngle) {
		Matrix3x2fStack poseStack = graphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(centerX, centerY);
		float scale = PonderConfig.client().indicatorScale.get().floatValue() * 0.75f;
		poseStack.scale(scale, scale);

		int index = Math.floorMod(Math.round(snappedAngle / 22.5f), 16);
		int color = ARGB.color((int) (Math.clamp(alpha, 0f, 1f) * 255f), 255, 255, 255);
		graphics.blit(
			GuiPipeline.TEXTURED,
			PonderGuiTextures.PLACEMENT_INDICATOR_SHEET.location,
			-8, -8,
			0, index * 16,
			16, 16,
			16, 256,
			color
		);

		poseStack.popMatrix();
	}

	@Deprecated
	public static void textured(PoseStack ms, float centerX, float centerY, float alpha, float snappedAngle) {
		// No-op in 26.4.1 Vulkan-safe GUI pipeline; callers should migrate to textured(GuiGraphicsExtractor, ...)
	}
}
