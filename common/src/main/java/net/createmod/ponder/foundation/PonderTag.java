package net.createmod.ponder.foundation;

import java.util.function.Supplier;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import net.createmod.catnip.gui.element.GuiGameElement;
import net.createmod.catnip.gui.element.ScreenElement;
import net.createmod.ponder.Ponder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class PonderTag implements ScreenElement {

	public static class Highlight {
		public static final Identifier ALL = Ponder.asResource("_all");
	}

	private final Identifier id;
	@Nullable
	private final Identifier textureIconLocation;
	@Nullable
	private final Supplier<ItemStack> itemIconSupplier;
	@Nullable
	private final Supplier<ItemStack> mainItemSupplier;
	@Nullable
	private ItemStack itemIcon;
	@Nullable
	private ItemStack mainItem;

	public PonderTag(Identifier id, @Nullable Identifier textureIconLocation, ItemStack itemIcon,
					 ItemStack mainItem) {
		this.id = id;
		this.textureIconLocation = textureIconLocation;
		this.itemIconSupplier = null;
		this.mainItemSupplier = null;
		this.itemIcon = itemIcon;
		this.mainItem = mainItem;
	}

	public PonderTag(Identifier id, @Nullable Identifier textureIconLocation, Supplier<ItemStack> itemIconSupplier,
					 Supplier<ItemStack> mainItemSupplier) {
		this.id = id;
		this.textureIconLocation = textureIconLocation;
		this.itemIconSupplier = itemIconSupplier;
		this.mainItemSupplier = mainItemSupplier;
	}

	public Identifier getId() {
		return id;
	}

	public ItemStack getItemIcon() {
		if (itemIcon == null) {
			itemIcon = itemIconSupplier != null ? itemIconSupplier.get() : ItemStack.EMPTY;
		}
		return itemIcon;
	}

	public ItemStack getMainItem() {
		if (mainItem == null) {
			mainItem = mainItemSupplier != null ? mainItemSupplier.get() : ItemStack.EMPTY;
		}
		return mainItem;
	}

	public String getTitle() {
		return PonderIndex.getLangAccess().getTagName(id);
	}

	public String getDescription() {
		return PonderIndex.getLangAccess().getTagDescription(id);
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, int x, int y) {
		Matrix3x2fStack poseStack = graphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(x, y);
		if (textureIconLocation != null) {
			poseStack.scale(0.25f, 0.25f);
			graphics.blit(GuiPipeline.TEXTURED, textureIconLocation, 0, 0, 0, 0, 64, 64, 64, 64);
		} else {
			ItemStack icon = getItemIcon();
			if (!icon.isEmpty()) {
				poseStack.translate(-2, -2);
				poseStack.scale(1.25f, 1.25f);
				GuiGameElement.of(icon)
					.render(graphics);
			}
		}
		poseStack.popMatrix();
	}

	@Override
	public boolean equals(Object other) {
		if (this == other)
			return true;

		if (!(other instanceof PonderTag otherTag))
			return false;

		return getId().equals(otherTag.getId());
	}
}
