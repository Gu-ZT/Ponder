package net.createmod.catnip.placement;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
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

		CClient.PlacementIndicatorSetting mode = PonderConfig.client().placementIndicator.get();
		if (mode == CClient.PlacementIndicatorSetting.NONE)
			return;

		textured(graphics, centerX, centerY, a, snappedAngle);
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
