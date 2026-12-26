package net.createmod.catnip.gui.element;

import net.createmod.catnip.data.Couple;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class BoxElement extends AbstractRenderElement {
	public static final Couple<Color> COLOR_VANILLA_BORDER = Couple.create(
		new Color(0x50_5000ff, true),
		new Color(0x50_28007f, true)
	).map(Color::setImmutable);
	public static final Color COLOR_VANILLA_BACKGROUND = new Color(0xf0_100010, true).setImmutable();
	public static final Color COLOR_BACKGROUND_FLAT = new Color(0xff_000000, true).setImmutable();
	public static final Color COLOR_BACKGROUND_TRANSPARENT = new Color(0xdd_000000, true).setImmutable();

	protected Color background = COLOR_VANILLA_BACKGROUND;
	protected Color borderTop = COLOR_VANILLA_BORDER.getFirst();
	protected Color borderBot = COLOR_VANILLA_BORDER.getSecond();
	protected int borderOffset = 2;

	@SuppressWarnings("unchecked")
	public <T extends BoxElement> T withBackground(Color color) {
		this.background = color;
		return (T) this;
	}

	public <T extends BoxElement> T withBackground(int color) {
		return withBackground(new Color(color, true));
	}

	@SuppressWarnings("unchecked")
	public <T extends BoxElement> T flatBorder(Color color) {
		this.borderTop = color;
		this.borderBot = color;
		return (T) this;
	}

	public <T extends BoxElement> T flatBorder(int color) {
		return flatBorder(new Color(color, true));
	}

	@SuppressWarnings("unchecked")
	public <T extends BoxElement> T gradientBorder(Couple<Color> colors) {
		this.borderTop = colors.getFirst();
		this.borderBot = colors.getSecond();
		return (T) this;
	}

	@SuppressWarnings("unchecked")
	public <T extends BoxElement> T gradientBorder(Color top, Color bot) {
		this.borderTop = top;
		this.borderBot = bot;
		return (T) this;
	}

	public <T extends BoxElement> T gradientBorder(int top, int bot) {
		return gradientBorder(new Color(top, true), new Color(bot, true));
	}

	@SuppressWarnings("unchecked")
	public <T extends BoxElement> T withBorderOffset(int offset) {
		this.borderOffset = offset;
		return (T) this;
	}

	@Override
	public void render(GuiGraphicsExtractor graphics) {
		renderBox(graphics);
	}

	protected void renderBox(GuiGraphicsExtractor graphics) {
		int cBg = background.copy().scaleAlpha(alpha).getRGB();
		int cTop = borderTop.copy().scaleAlpha(alpha).getRGB();
		int cBot = borderBot.copy().scaleAlpha(alpha).getRGB();

		int x0 = (int) x;
		int y0 = (int) y;
		int x1 = x0 + width;
		int y1 = y0 + height;
		int o = borderOffset;

		// Inner background
		graphics.fill(x0 - o - 1, y0 - o, x1 + o + 1, y1 + o, cBg);
		graphics.fill(x0 - o, y0 - o - 1, x1 + o, y0 - o, cBg);
		graphics.fill(x0 - o, y1 + o, x1 + o, y1 + o + 1, cBg);

		// Gradient border
		graphics.fillGradient(x0 - o, y0 - o, x0 - o + 1, y1 + o, cTop, cBot);
		graphics.fillGradient(x1 + o - 1, y0 - o, x1 + o, y1 + o, cTop, cBot);
		graphics.fill(x0 - o, y0 - o, x1 + o, y0 - o + 1, cTop);
		graphics.fill(x0 - o, y1 + o - 1, x1 + o, y1 + o, cBot);
	}
}
