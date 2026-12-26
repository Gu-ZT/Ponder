package net.createmod.ponder.foundation.registration;

import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.createmod.ponder.api.registration.TagBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public class PonderTagBuilder implements TagBuilder {

	final Identifier id;
	private final Consumer<PonderTagBuilder> onFinish;

	String title = "NO_TITLE";
	String description = "NO_DESCRIPTION";
	boolean addToIndex = false;
	@Nullable
	Identifier textureIconLocation;
	Supplier<ItemStack> itemIcon = () -> ItemStack.EMPTY;
	Supplier<ItemStack> mainItem = () -> ItemStack.EMPTY;

	public PonderTagBuilder(Identifier id, Consumer<PonderTagBuilder> onFinish) {
		this.id = id;
		this.onFinish = onFinish;
	}

	@Override
	public TagBuilder title(String title) {
		this.title = title;
		return this;
	}

	@Override
	public TagBuilder description(String description) {
		this.description = description;
		return this;
	}

	@Override
	public TagBuilder addToIndex() {
		this.addToIndex = true;
		return this;
	}

	@Override
	public TagBuilder icon(Identifier location) {
		this.textureIconLocation = Identifier.fromNamespaceAndPath(location.getNamespace(), "textures/ponder/tag/" + location.getPath() + ".png");
		return this;
	}

	@Override
	public TagBuilder icon(String path) {
		this.textureIconLocation = Identifier.fromNamespaceAndPath(id.getNamespace(), "textures/ponder/tag/" + path + ".png");
		return this;
	}

	@Override
	public TagBuilder idAsIcon() {
		return icon(id);
	}

	@Override
	public TagBuilder item(ItemLike item, boolean useAsIcon, boolean useAsMainItem) {
		Supplier<ItemStack> stackSupplier = () -> {
			Item resolved = item.asItem();
			if (resolved == Items.AIR || !resolved.builtInRegistryHolder().areComponentsBound())
				return ItemStack.EMPTY;
			return new ItemStack(resolved);
		};
		if (useAsIcon)
			this.itemIcon = stackSupplier;
		if (useAsMainItem)
			this.mainItem = stackSupplier;
		return this;
	}

	@Override
	public void register() {
		onFinish.accept(this);
	}
}
