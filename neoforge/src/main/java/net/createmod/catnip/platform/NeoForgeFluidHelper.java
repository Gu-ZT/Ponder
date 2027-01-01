package net.createmod.catnip.platform;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.platform.services.ModFluidHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;

public class NeoForgeFluidHelper implements ModFluidHelper<FluidStack> {
	@Override
	public int getColor(FluidStack stack, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
		Fluid fluid = stack.getFluid();
		FluidState state = fluid.defaultFluidState();
		FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(state);
		if (model.fluidTintSource() != null) {
			int color = (level != null && pos != null)
				? model.fluidTintSource().colorInWorld(state, level.getBlockState(pos), level, pos)
				: model.fluidTintSource().colorAsStack(stack);
			if ((color & 0xFF000000) == 0) {
				color |= 0xFF000000;
			}
			return color;
		}
		return 0xFFFFFFFF;
	}

	@Override
	public int getLuminosity(FluidStack fluid) {
		return fluid.getFluid().getExtendedProperties().getLightEmission();
	}

	@Override
	@Nullable
	public TextureAtlasSprite getStillTexture(FluidStack fluid) {
		FluidState state = fluid.getFluid().defaultFluidState();
		FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(state);
		return model.stillMaterial().sprite();
	}

	@Override
	public boolean isLighterThanAir(FluidStack fluid) {
		return false;
	}

	@Override
	public FluidStack toStack(FluidState state) {
		return new FluidStack(state.getType(), 1000);
	}
}
