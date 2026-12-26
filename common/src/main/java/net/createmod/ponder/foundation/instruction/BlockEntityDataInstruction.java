package net.createmod.ponder.foundation.instruction;

import java.util.function.UnaryOperator;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.PonderScene;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;

public class BlockEntityDataInstruction extends WorldModifyInstruction {

	private static final Logger SLF4J_LOGGER = LogUtils.getLogger();

	private final boolean redraw;
	private final UnaryOperator<CompoundTag> data;
	private final Class<? extends BlockEntity> type;

	public BlockEntityDataInstruction(Selection selection, Class<? extends BlockEntity> type,
									  UnaryOperator<CompoundTag> data, boolean redraw) {
		super(selection);
		this.type = type;
		this.data = data;
		this.redraw = redraw;
	}

	@Override
	protected void runModification(Selection selection, PonderScene scene) {
		PonderLevel level = scene.getWorld();
		selection.forEach(pos -> {
			if (!level.getBounds()
				.isInside(pos))
				return;
			BlockEntity blockEntity = level.getBlockEntity(pos);
			if (!type.isInstance(blockEntity))
				return;
			CompoundTag apply = data.apply(blockEntity.saveWithFullMetadata(level.registryAccess()));
			try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(blockEntity.problemPath(), SLF4J_LOGGER)) {
				blockEntity.loadWithComponents(TagValueInput.create(reporter, level.registryAccess(), apply));
			}
		});
	}

	@Override
	protected boolean needsRedraw() {
		return redraw;
	}

}
