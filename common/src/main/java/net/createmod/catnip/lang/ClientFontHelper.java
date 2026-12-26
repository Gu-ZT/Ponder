package net.createmod.catnip.lang;

import java.text.BreakIterator;
import java.util.LinkedList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.catnip.platform.CatnipClientServices;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class ClientFontHelper {

	public static List<String> cutString(Font font, String text, int maxWidthPerLine) {
		// Split words
		List<String> words = new LinkedList<>();
		BreakIterator iterator = BreakIterator.getLineInstance(CatnipClientServices.CLIENT_HOOKS.getCurrentLocale());
		iterator.setText(text);
		int start = iterator.first();
		for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
			String word = text.substring(start, end);
			words.add(word);
		}
		// Apply hard wrap
		List<String> lines = new LinkedList<>();
		StringBuilder currentLine = new StringBuilder();
		int width = 0;
		for (String word : words) {
			int newWidth = font.width(word);
			if (width + newWidth > maxWidthPerLine) {
				if (width > 0) {
					String line = currentLine.toString();
					lines.add(line);
					currentLine = new StringBuilder();
					width = 0;
				} else {
					lines.add(word);
					continue;
				}
			}
			currentLine.append(word);
			width += newWidth;
		}
		if (width > 0) {
			lines.add(currentLine.toString());
		}
		return lines;
	}

	public static void drawSplitString(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int width,
									   int color) {
		List<String> list = cutString(font, text, width);

		for (String s : list) {
			int drawX = x;
			if (font.isBidirectional()) {
				int i = font.width(font.bidirectionalShaping(s));
				drawX += width - i;
			}

			graphics.text(font, s, drawX, y, color, false);
			y += 9;
		}
	}

	@Deprecated
	public static void drawSplitString(GuiGraphicsExtractor graphics, PoseStack ms, Font font, String text, int x, int y, int width,
									   int color) {
		drawSplitString(graphics, font, text, x, y, width, color);
	}
}
