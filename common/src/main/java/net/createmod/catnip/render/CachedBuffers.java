package net.createmod.catnip.render;

import java.util.function.Supplier;

import org.apache.commons.lang3.tuple.Pair;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.SuperByteBufferCache.Compartment;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class CachedBuffers {
	public static final Compartment<BlockState> GENERIC_BLOCK = new Compartment<>();
	public static final Compartment<PartialModel> PARTIAL = new Compartment<>();
	public static final Compartment<Pair<Direction, PartialModel>> DIRECTIONAL_PARTIAL = new Compartment<>();
	public static final Compartment<BlockStateModel> BLOCK_STATE_MODEL = new Compartment<>();

	static {
		SuperByteBufferCache cache = SuperByteBufferCache.getInstance();
		cache.registerCompartment(GENERIC_BLOCK);
		cache.registerCompartment(PARTIAL);
		cache.registerCompartment(DIRECTIONAL_PARTIAL);
		cache.registerCompartment(BLOCK_STATE_MODEL);
	}

	public static SuperByteBuffer block(BlockState toRender) {
		return block(GENERIC_BLOCK, toRender);
	}

	public static SuperByteBuffer block(Compartment<BlockState> compartment, BlockState toRender) {
		return SuperByteBufferCache.getInstance().get(
			compartment,
			toRender,
			() -> SuperBufferFactory.getInstance().createForBlock(toRender)
		);
	}

	public static SuperByteBuffer blockStateModel(BlockStateModel toRender, BlockState referenceState) {
		return blockStateModel(BLOCK_STATE_MODEL, toRender, referenceState);
	}

	public static SuperByteBuffer blockStateModel(Compartment<BlockStateModel> compartment, BlockStateModel toRender, BlockState referenceState) {
		return SuperByteBufferCache.getInstance().get(
			compartment,
			toRender,
			() -> SuperBufferFactory.getInstance().createForBlock(toRender, referenceState)
		);
	}

	public static SuperByteBuffer partial(PartialModel partial, BlockState referenceState) {
		return SuperByteBufferCache.getInstance().get(
			PARTIAL,
			partial,
			() -> SuperBufferFactory.getInstance().createForBlock(partial.get(), referenceState)
		);
	}

	public static SuperByteBuffer partial(PartialModel partial, BlockState referenceState, Supplier<PoseStack> modelTransform) {
		return SuperByteBufferCache.getInstance().get(
			PARTIAL,
			partial,
			() -> SuperBufferFactory.getInstance().createForBlock(partial.get(), referenceState, modelTransform.get())
		);
	}

	public static SuperByteBuffer partialFacing(PartialModel partial, BlockState referenceState) {
		Direction facing = referenceState.getValue(BlockStateProperties.FACING);
		return partialFacing(partial, referenceState, facing);
	}

	public static SuperByteBuffer partialFacing(PartialModel partial, BlockState referenceState, Direction facing) {
		return partialDirectional(partial, referenceState, facing, rotateToFace(facing));
	}

	public static SuperByteBuffer partialFacingVertical(PartialModel partial, BlockState referenceState, Direction facing) {
		return partialDirectional(partial, referenceState, facing, rotateToFaceVertical(facing));
	}

	public static SuperByteBuffer partialDirectional(
		PartialModel partial,
		BlockState referenceState,
		Direction dir,
		Supplier<PoseStack> modelTransform
	) {
		return SuperByteBufferCache.getInstance().get(
			DIRECTIONAL_PARTIAL,
			Pair.of(dir, partial),
			() -> SuperBufferFactory.getInstance().createForBlock(partial.get(), referenceState, modelTransform.get())
		);
	}

	public static Supplier<PoseStack> rotateToFace(Direction facing) {
		return () -> {
			PoseStack stack = new PoseStack();
			stack.translate(0.5, 0.5, 0.5);
			stack.rotate(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing)));
			stack.rotate(Axis.XP.rotationDegrees(AngleHelper.verticalAngle(facing)));
			stack.translate(-0.5, -0.5, -0.5);
			return stack;
		};
	}

	public static Supplier<PoseStack> rotateToFaceVertical(Direction facing) {
		return () -> {
			PoseStack stack = new PoseStack();
			stack.translate(0.5, 0.5, 0.5);
			stack.rotate(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing)));
			stack.rotate(Axis.XP.rotationDegrees(AngleHelper.verticalAngle(facing) + 90));
			stack.translate(-0.5, -0.5, -0.5);
			return stack;
		};
	}
}
