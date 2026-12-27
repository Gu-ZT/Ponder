package net.createmod.ponder.foundation.ui;

import org.joml.Matrix4f;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.render.SubmitNodeSuperRenderTypeBuffer;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.PonderScene.SceneTransform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class PonderSceneRenderer extends PictureInPictureRenderer<PonderSceneRenderState> {

	public PonderSceneRenderer() {
		super();
	}

	@Override
	protected void renderToTexture(PonderSceneRenderState state, PoseStack poseStack, SubmitNodeCollector queue) {
		Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
		poseStack.pushPose();
		poseStack.setIdentity();

		renderScene(state, poseStack, queue);

		poseStack.popPose();
	}

	private void renderScene(PonderSceneRenderState state, PoseStack poseStack, SubmitNodeCollector queue) {
		float partialTicks = state.partialTicks();
		SuperRenderTypeBuffer buffer = new SubmitNodeSuperRenderTypeBuffer(queue);
		PonderScene scene = state.scene();

		poseStack.pushPose();
		SceneTransform transform = scene.getTransform();
		transform.updateScreenParams(state.width(), state.height(), state.slide(), state.guiScale());
		transform.apply(poseStack, partialTicks);
		transform.updateSceneRVE(partialTicks);
		scene.renderScene(buffer, queue, poseStack, partialTicks);
		buffer.draw();

		// kool shadow fx
		if (!scene.shouldHidePlatformShadow()) {
			poseStack.pushPose();
			poseStack.translate(scene.getBasePlateOffsetX(), 0, scene.getBasePlateOffsetZ());
			UIRenderHelper.flipForGuiRender(poseStack);

			float flash = state.finishingFlash().getValue(partialTicks) * .9f;
			float alpha = flash;
			flash *= flash;
			flash = ((flash * 2) - 1);
			flash *= flash;
			flash = 1 - flash;

			for (int f = 0; f < 4; f++) {
				poseStack.translate(scene.getBasePlateSize(), 0, 0);
				poseStack.pushPose();
				poseStack.translate(0, 0, -1 / 1024f);
				if (flash > 0) {
					poseStack.pushPose();
					poseStack.scale(1, .5f + flash * .75f, 1);
					submitGradientQuad(poseStack, queue, 0, -1, -scene.getBasePlateSize(), 0,
						new Color(0x00_c6ffc9).getRGB(), new Color(0xaa_c6ffc9).scaleAlpha(alpha).getRGB());
					poseStack.popPose();
				}
				poseStack.translate(0, 0, 2 / 1024f);
				submitGradientQuad(poseStack, queue, 0, 0, -scene.getBasePlateSize(), 4,
					new Color(0x66_000000).getRGB(), new Color(0x00_000000).getRGB());
				poseStack.popPose();
				poseStack.rotateDegrees(Axis.YP, -90);
			}
			poseStack.popPose();
		}

		poseStack.popPose();
	}

	private static void submitGradientQuad(PoseStack poseStack, SubmitNodeCollector queue,
										   int x0, int y0, int x1, int y1, int col1, int col2) {
		queue.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, vc) -> {
			Matrix4f mat = pose.pose();
			vc.addVertex(mat, x0, y0, 0).setColor(col1);
			vc.addVertex(mat, x0, y1, 0).setColor(col2);
			vc.addVertex(mat, x1, y1, 0).setColor(col2);
			vc.addVertex(mat, x1, y0, 0).setColor(col1);
		});
	}

	@Override
	protected String getTextureLabel() {
		return "PonderScene";
	}

	@Override
	public Class<PonderSceneRenderState> getRenderStateClass() {
		return PonderSceneRenderState.class;
	}
}
