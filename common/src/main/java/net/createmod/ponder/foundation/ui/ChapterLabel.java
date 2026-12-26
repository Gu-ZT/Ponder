package net.createmod.ponder.foundation.ui;

import java.util.function.BiConsumer;

import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.createmod.ponder.foundation.PonderChapter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

public class ChapterLabel extends AbstractSimiWidget {

	private final PonderChapter chapter;
	private final PonderButton button;

	public ChapterLabel(PonderChapter chapter, int x, int y, BiConsumer<Integer, Integer> onClick) {
		super(x, y, 175, 38);

		this.button = new PonderButton(x + 4, y + 4, 30, 30)
			.showing(chapter)
			.withCallback(onClick);

		this.chapter = chapter;
	}

	@Override
	public void doRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		UIRenderHelper.streak(graphics, 0, getX(), getY() + height / 2, height - 2, width);
		graphics.text(Minecraft.getInstance().font, chapter.getTitle(), getX() + 50,
			getY() + 20, UIRenderHelper.COLOR_TEXT_ACCENT.getFirst().getRGB());

		button.doRender(graphics, mouseX, mouseY, partialTicks);
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		if (!button.isMouseOver(event.x(), event.y()))
			return;

		button.runCallback(event.x(), event.y());
	}
}
