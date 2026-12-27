package net.createmod.catnip.gui.element;

import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.gui.ILightingSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;

public class GuiGameElement {
	public static GuiRenderBuilder of(ItemStack stack) {
		return new GuiItemRenderBuilder(stack);
	}

	public static GuiRenderBuilder of(ItemLike itemProvider) {
		return new GuiItemRenderBuilder(itemProvider);
	}

	public static GuiRenderBuilder of(BlockState state) {
		return new GuiBlockStateRenderBuilder(state);
	}

	public static GuiRenderBuilder of(BlockState state, @Nullable BlockEntity blockEntity) {
		return new GuiBlockEntityRenderBuilder(state, blockEntity);
	}

	public static GuiRenderBuilder of(BlockEntity blockEntity) {
		return of(blockEntity.getBlockState(), blockEntity);
	}

	public static GuiRenderBuilder of(PartialModel partial) {
		return new GuiBlockPartialRenderBuilder(partial);
	}

	public static GuiRenderBuilder of(Fluid fluid) {
		BlockState legacy = fluid.defaultFluidState().createLegacyBlock();
		if (legacy.hasProperty(LiquidBlock.LEVEL)) {
			legacy = legacy.setValue(LiquidBlock.LEVEL, 0);
		}
		return new GuiBlockStateRenderBuilder(legacy);
	}

	public abstract static class GuiRenderBuilder extends AbstractRenderElement {
		protected double xLocal, yLocal, zLocal;
		protected double xRot, yRot, zRot;
		protected double scale = 1;
		protected int color = 0xFFFFFF;
		protected int padding = 0;
		protected Vector2f rotationOffset = new Vector2f();
		protected float rotationOffsetZ = 0;
		@Nullable
		protected ILightingSettings customLighting = null;

		public GuiRenderBuilder atLocal(double x, double y, double z) {
			this.xLocal = x;
			this.yLocal = y;
			this.zLocal = z;
			return this;
		}

		public GuiRenderBuilder rotate(double xRot, double yRot, double zRot) {
			this.xRot = xRot;
			this.yRot = yRot;
			this.zRot = zRot;
			return this;
		}

		public GuiRenderBuilder rotateBlock(double xRot, double yRot, double zRot) {
			return this.rotate(xRot, yRot, zRot)
				.withRotationOffset(new Vec3(0.5, 0.5, 0.5));
		}

		public GuiRenderBuilder scale(double scale) {
			this.scale = scale;
			return this;
		}

		public GuiRenderBuilder color(int color) {
			this.color = color;
			return this;
		}

		public GuiRenderBuilder padding(int padding) {
			this.padding = padding;
			return this;
		}

		public GuiRenderBuilder withRotationOffset(Vector2f offset) {
			this.rotationOffset = offset;
			this.rotationOffsetZ = 0;
			return this;
		}

		public GuiRenderBuilder withRotationOffset(Vec3 offset) {
			this.rotationOffset = new Vector2f((float) offset.x, (float) offset.y);
			this.rotationOffsetZ = (float) offset.z;
			return this;
		}

		public GuiRenderBuilder lighting(ILightingSettings lighting) {
			this.customLighting = lighting;
			return this;
		}

		protected void prepareMatrix(Matrix3x2fStack poseStack) {
			poseStack.pushMatrix();
			poseStack.translate(x + padding, y + padding);
			poseStack.scale((float) scale, (float) scale);
			poseStack.translate((float) xLocal, (float) yLocal);
		}

		protected void cleanUpMatrix(Matrix3x2fStack poseStack) {
			poseStack.popMatrix();
		}

		protected void submitPipModel(
			GuiGraphicsExtractor graphics,
			@Nullable BlockState blockState,
			@Nullable BlockEntity blockEntity,
			@Nullable PartialModel partialModel
		) {
			float renderScale = (float) scale;
			if (Math.abs(renderScale) < 1e-4f)
				return;

			float originX = x + padding;
			float originY = y + padding;
			float centerX = originX + (float) (xLocal + 0.5) * renderScale;
			float centerY = originY + (float) (yLocal - 0.5) * renderScale;
			int halfExtent = Math.max(16, (int) Math.ceil(Math.abs(renderScale) * 1.75 + Math.max(0, padding) + 4));
			int x0 = Mth.floor(centerX - halfExtent);
			int y0 = Mth.floor(centerY - halfExtent);
			int x1 = Mth.ceil(centerX + halfExtent);
			int y1 = Mth.ceil(centerY + halfExtent);

			int guiScale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
			graphics.submitPictureInPictureRenderState(new GuiGameElementRenderState(
				new Matrix3x2f(graphics.pose()),
				graphics.peekScissorStack(),
				x0,
				y0,
				x1,
				y1,
				originX,
				originY,
				renderScale,
				(float) xLocal,
				(float) yLocal,
				(float) zLocal,
				(float) xRot,
				(float) yRot,
				(float) zRot,
				rotationOffset.x,
				rotationOffset.y,
				rotationOffsetZ,
				color,
				customLighting,
				blockState,
				blockEntity,
				partialModel,
				guiScale
			));
		}
	}

	private static ItemStack safeStack(@Nullable ItemLike provider) {
		if (provider == null)
			return ItemStack.EMPTY;
		Item item = provider.asItem();
		if (item == Items.AIR || !item.builtInRegistryHolder().areComponentsBound())
			return ItemStack.EMPTY;
		return new ItemStack(item);
	}

	public static class GuiItemRenderBuilder extends GuiRenderBuilder {
		private final ItemStack stack;

		public GuiItemRenderBuilder(ItemStack stack) {
			this.stack = stack;
		}

		public GuiItemRenderBuilder(@Nullable ItemLike provider) {
			this(safeStack(provider));
		}

		@Override
		public void render(GuiGraphicsExtractor graphics) {
			if (stack.isEmpty())
				return;
			Matrix3x2fStack poseStack = graphics.pose();
			prepareMatrix(poseStack);
			graphics.item(this.stack, 0, 0);
			cleanUpMatrix(poseStack);
		}
	}

	public static class GuiBlockStateRenderBuilder extends GuiRenderBuilder {
		protected final BlockState blockState;
		protected final ItemStack fallbackStack;

		public GuiBlockStateRenderBuilder(@Nullable BlockState blockState) {
			this.blockState = blockState == null ? Blocks.AIR.defaultBlockState() : blockState;
			this.fallbackStack = safeStack(this.blockState.getBlock());
		}

		@Override
		public void render(GuiGraphicsExtractor graphics) {
			if (blockState.isAir() && blockState.getFluidState().isEmpty())
				return;
			submitPipModel(graphics, blockState, null, null);
		}
	}

	public static class GuiBlockEntityRenderBuilder extends GuiBlockStateRenderBuilder {
		@Nullable
		protected final BlockEntity blockEntity;

		public GuiBlockEntityRenderBuilder(BlockState blockState, @Nullable BlockEntity blockEntity) {
			super(blockState);
			this.blockEntity = blockEntity;
		}

		@Override
		public void render(GuiGraphicsExtractor graphics) {
			if (blockState.isAir() && blockEntity == null)
				return;
			submitPipModel(graphics, blockState, blockEntity, null);
		}
	}

	public static class GuiBlockPartialRenderBuilder extends GuiRenderBuilder {
		protected final PartialModel partial;

		public GuiBlockPartialRenderBuilder(PartialModel partial) {
			this.partial = partial;
		}

		@Override
		public void render(GuiGraphicsExtractor graphics) {
			if (partial == null)
				return;
			submitPipModel(graphics, Blocks.AIR.defaultBlockState(), null, partial);
		}
	}
}
