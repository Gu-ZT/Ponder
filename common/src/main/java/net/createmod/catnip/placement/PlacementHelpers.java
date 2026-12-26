package net.createmod.catnip.placement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class PlacementHelpers {
	private static final List<IPlacementHelper> helpers = new ArrayList<>();
	private static final List<IPlacementHelper> helpersView = Collections.unmodifiableList(helpers);

	public static int register(IPlacementHelper helper) {
		helpers.add(helper);
		return helpers.size() - 1;
	}

	public static IPlacementHelper get(int id) {
		if (id < 0 || id >= helpers.size())
			throw new ArrayIndexOutOfBoundsException("id " + id + " for placement helper not known");
		return helpers.get(id);
	}

	public static List<IPlacementHelper> get() {
		return helpersView;
	}

	public static List<IPlacementHelper> getHelpersView() {
		return helpersView;
	}

	public static List<IPlacementHelper> getFiltered(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray) {
		ItemStack heldItem = player.getMainHandItem();
		return helpers.stream()
			.filter(h -> h.matchesItem(heldItem) && h.matchesState(state))
			.collect(Collectors.toList());
	}
}
