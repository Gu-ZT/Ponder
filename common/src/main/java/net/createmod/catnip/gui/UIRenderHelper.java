package net.createmod.catnip.gui;

import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Constants;

import net.createmod.catnip.data.Couple;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class UIRenderHelper {
	public static final Couple<Color> COLOR_TEXT = Couple.create(
		new Color(0xff_eeeeee),
		new Color(0xff_a3a3a3)
	).map(Color::setImmutable);
	public static final Couple<Color> COLOR_TEXT_DARKER = Couple.create(
		new Color(0xff_a3a3a3),
		new Color(0xff_808080)
	).map(Color::setImmutable);
	public static final Couple<Color> COLOR_TEXT_ACCENT = Couple.create(
		new Color(0xff_ddeeff),
		new Color(0xff_a0b0c0)
	).map(Color::setImmutable);
	public static final Couple<Color> COLOR_TEXT_STRONG_ACCENT = Couple.create(
		new Color(0xff_8ab6d6),
		new Color(0xff_6e92ab)
	).map(Color::setImmutable);

	public static final Color COLOR_STREAK = new Color(0x101010, false).setImmutable();

	@Nullable
	private static Identifier lastBoundTexture;

	public static void init() {
		// No-op in MC 26.4.1 (Vulkan/OpenGL dual-backend uses GuiGraphicsExtractor strata instead of raw GL FBOs)
	}

	public static void updateWindowSize(Window mainWindow) {
		// No-op in MC 26.4.1
	}

	public static void setLastBoundTexture(@Nullable Identifier location) {
		lastBoundTexture = location;
	}

	public static void streak(GuiGraphicsExtractor graphics, float angle, int x, int y, int breadth, int length) {
		streak(graphics, angle, x, y, breadth, length, COLOR_STREAK);
	}

	public static void streak(GuiGraphicsExtractor graphics, float angle, int x, int y, int breadth, int length, Color c) {
		Color color = c.copy().setImmutable();
		Color c1 = color.scaleAlpha(0.625f);
		Color c2 = color.scaleAlpha(0.5f);
		Color c3 = color.scaleAlpha(0.0625f);
		Color c4 = color.scaleAlpha(0f);

		Matrix3x2fStack poseStack = graphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(x, y);
		poseStack.rotate((angle - 90) * Constants.DEG_TO_RAD);

		streak(graphics, breadth / 2, length, c1, c2, c3, c4);

		poseStack.popMatrix();
	}

	private static void streak(GuiGraphicsExtractor graphics, int width, int height, Color c1, Color c2, Color c3, Color c4) {
		if (NavigatableSimiScreen.isCurrentlyRenderingPreviousScreen())
			return;

		double split1 = .5;
		double split2 = .75;
		graphics.fillGradient(-width, 0, width, (int) (split1 * height), c1.getRGB(), c2.getRGB());
		graphics.fillGradient(-width, (int) (split1 * height), width, (int) (split2 * height), c2.getRGB(), c3.getRGB());
		graphics.fillGradient(-width, (int) (split2 * height), width, height, c3.getRGB(), c4.getRGB());
	}

	public static void angledGradient(GuiGraphicsExtractor graphics, float angle, int x, int y, float breadth, float length, Couple<Color> c) {
		angledGradient(graphics, angle, x, y, c.getFirst(), c.getSecond(), breadth, length);
	}

	public static void angledGradient(GuiGraphicsExtractor graphics, float angle, int x, int y, int z, float breadth, float length, Couple<Color> c) {
		angledGradient(graphics, angle, x, y, breadth, length, c.getFirst(), c.getSecond());
	}

	public static void angledGradient(GuiGraphicsExtractor graphics, float angle, int x, int y, int z, float breadth, float length, Color startColor, Color endColor) {
		angledGradient(graphics, angle, x, y, breadth, length, startColor, endColor);
	}

	private static void angledGradient(GuiGraphicsExtractor graphics, float angle, int x, int y, Color startColor, Color endColor, float breadth, float length) {
		angledGradient(graphics, angle, x, y, breadth, length, startColor, endColor);
	}

	public static void angledGradient(GuiGraphicsExtractor graphics, float angle, int x, int y, float breadth, float length, Color startColor, Color endColor) {
		Matrix3x2fStack poseStack = graphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(x, y);
		poseStack.rotate((angle - 90) * Constants.DEG_TO_RAD);

		int w = Math.round(breadth / 2f);
		graphics.fillGradient(-w, 0, w, Math.round(length), startColor.getRGB(), endColor.getRGB());

		poseStack.popMatrix();
	}

	public static void drawGradientRect(GuiGraphicsExtractor graphics, float left, float top, float right, float bottom, Color startColor, Color endColor) {
		graphics.fillGradient(Math.round(left), Math.round(top), Math.round(right), Math.round(bottom), startColor.getRGB(), endColor.getRGB());
	}

	public static void breadcrumbArrow(GuiGraphicsExtractor graphics, int x, int y, int z, int width, int height, int indent, Couple<Color> colors) {
		breadcrumbArrow(graphics, x, y, width, height, indent, colors.getFirst(), colors.getSecond());
	}

	public static void breadcrumbArrow(GuiGraphicsExtractor graphics, int x, int y, int z, int width, int height, int indent, Color startColor, Color endColor) {
		breadcrumbArrow(graphics, x, y, width, height, indent, startColor, endColor);
	}

	public static void breadcrumbArrow(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int indent, Couple<Color> colors) {
		breadcrumbArrow(graphics, x, y, width, height, indent, colors.getFirst(), colors.getSecond());
	}

	public static void breadcrumbArrow(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int indent, Color startColor, Color endColor) {
		graphics.fillGradient(x, y, x + width, y + height, startColor.getRGB(), endColor.getRGB());
	}

	public static void drawColoredTexture(GuiGraphicsExtractor graphics, Color c, int x, int y, int texLeft, int texTop, int width, int height) {
		if (lastBoundTexture != null) {
			drawColoredTexture(graphics, lastBoundTexture, c, x, y, texLeft, texTop, width, height, 256, 256);
		}
	}

	public static void drawColoredTexture(GuiGraphicsExtractor graphics, Color c, int x, int y, int z, float texLeft, float texTop, int width, int height, int sheetWidth, int sheetHeight) {
		if (lastBoundTexture != null) {
			drawColoredTexture(graphics, lastBoundTexture, c, x, y, texLeft, texTop, width, height, sheetWidth, sheetHeight);
		}
	}

	public static void drawColoredTexture(GuiGraphicsExtractor graphics, Identifier texture, Color c, int x, int y, int texLeft, int texTop, int width, int height) {
		drawColoredTexture(graphics, texture, c, x, y, (float) texLeft, (float) texTop, width, height, 256, 256);
	}

	public static void drawColoredTexture(GuiGraphicsExtractor graphics, Identifier texture, Color c, int x, int y, float texLeft, float texTop, int width, int height, int sheetWidth, int sheetHeight) {
		graphics.blit(GuiPipeline.TEXTURED, texture, x, y, texLeft, texTop, width, height, sheetWidth, sheetHeight, c.getRGB());
	}

	public static void drawColoredTexture(GuiGraphicsExtractor graphics, TextureSetup texture, Color c, int x, int y, int texLeft, int texTop, int width, int height) {
		if (lastBoundTexture != null) {
			drawColoredTexture(graphics, lastBoundTexture, c, x, y, texLeft, texTop, width, height, 256, 256);
		}
	}

	public static void drawStretched(GuiGraphicsExtractor graphics, int left, int top, int w, int h, int z, TextureSheetSegment tex) {
		drawStretched(graphics, left, top, w, h, tex);
	}

	public static void drawStretched(GuiGraphicsExtractor graphics, int left, int top, int w, int h, TextureSheetSegment tex) {
		graphics.blit(
			GuiPipeline.TEXTURED,
			tex.getLocation(),
			left, top,
			tex.getStartX(), tex.getStartY(),
			w, h,
			tex.getWidth(), tex.getHeight(),
			256, 256
		);
	}

	public static void drawCropped(GuiGraphicsExtractor graphics, int left, int top, int w, int h, int z, TextureSheetSegment tex) {
		drawCropped(graphics, left, top, w, h, tex);
	}

	public static void drawCropped(GuiGraphicsExtractor graphics, int left, int top, int w, int h, TextureSheetSegment tex) {
		graphics.blit(
			GuiPipeline.TEXTURED,
			tex.getLocation(),
			left, top,
			tex.getStartX(), tex.getStartY(),
			w, h,
			256, 256
		);
	}

	public static void flipForGuiRender(PoseStack poseStack) {
		poseStack.mulPose(new Matrix4f().scaling(1, -1, 1));
	}

	public static void flipForGuiRender(Matrix3x2fStack poseStack) {
		poseStack.scale(-1, -1);
		poseStack.rotate(180 * Mth.DEG_TO_RAD);
	}
}
