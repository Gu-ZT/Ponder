package net.createmod.catnip.nbt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.lang.Lang;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class NBTHelper {
	public static void putMarker(CompoundTag nbt, String marker) {
		nbt.store(marker, Unit.CODEC, Unit.INSTANCE);
	}

	public static <T extends Enum<?>> T readEnum(CompoundTag nbt, String key, Class<T> enumClass) {
		T[] enumConstants = enumClass.getEnumConstants();
		if (enumConstants == null)
			throw new IllegalArgumentException("Non-Enum class passed to readEnum: " + enumClass.getName());
		if (nbt.contains(key)) {
			String name = nbt.getStringOr(key, "");
			for (T t : enumConstants) {
				if (t.name().equals(name))
					return t;
			}
		}
		return enumConstants[0];
	}

	public static <T extends Enum<?>> void writeEnum(CompoundTag nbt, String key, T enumConstant) {
		nbt.putString(key, enumConstant.name());
	}

	public static BlockPos readBlockPos(CompoundTag nbt, String key) {
		Optional<BlockPos> pos = nbt.read(key, BlockPos.CODEC);
		if (pos.isPresent())
			return pos.get();
		CompoundTag oldTag = nbt.getCompoundOrEmpty(key);
		return new BlockPos(
			oldTag.getIntOr("X", 0),
			oldTag.getIntOr("Y", 0),
			oldTag.getIntOr("Z", 0)
		);
	}

	public static void writeBlockPos(CompoundTag nbt, String key, BlockPos pos) {
		nbt.store(key, BlockPos.CODEC, pos);
	}

	public static <T> ListTag writeCompoundList(Iterable<T> list, Function<T, CompoundTag> serializer) {
		ListTag listNBT = new ListTag();
		list.forEach(t -> {
			CompoundTag apply = serializer.apply(t);
			if (apply == null)
				return;
			listNBT.add(apply);
		});
		return listNBT;
	}

	public static <T> List<T> readCompoundList(ListTag listNBT, Function<CompoundTag, T> deserializer) {
		List<T> list = new ArrayList<>(listNBT.size());
		for (int i = 0; i < listNBT.size(); i++) {
			listNBT.getCompound(i).ifPresent(tag -> list.add(deserializer.apply(tag)));
		}
		return list;
	}

	public static void iterateCompoundList(ListTag listNBT, Consumer<CompoundTag> consumer) {
		for (int i = 0; i < listNBT.size(); i++) {
			listNBT.getCompound(i).ifPresent(consumer);
		}
	}

	public static ListTag writeItemList(Iterable<ItemStack> stacks, HolderLookup.Provider registries) {
		var ops = registries.createSerializationContext(NbtOps.INSTANCE);
		return writeCompoundList(stacks, stack -> {
			CompoundTag tag = new CompoundTag();
			if (!stack.isEmpty()) {
				ItemStack.OPTIONAL_CODEC.encodeStart(ops, stack).result()
					.ifPresent(encoded -> {
						if (encoded instanceof CompoundTag ct) {
							tag.merge(ct);
						}
					});
			}
			return tag;
		});
	}

	public static List<ItemStack> readItemList(ListTag stacks, HolderLookup.Provider registries) {
		var ops = registries.createSerializationContext(NbtOps.INSTANCE);
		return readCompoundList(stacks, tag -> {
			if (tag.isEmpty())
				return ItemStack.EMPTY;
			return ItemStack.OPTIONAL_CODEC.parse(ops, tag).result().orElse(ItemStack.EMPTY);
		});
	}

	public static ListTag writeAABB(AABB bb) {
		ListTag bbtag = new ListTag();
		bbtag.add(FloatTag.valueOf((float) bb.minX));
		bbtag.add(FloatTag.valueOf((float) bb.minY));
		bbtag.add(FloatTag.valueOf((float) bb.minZ));
		bbtag.add(FloatTag.valueOf((float) bb.maxX));
		bbtag.add(FloatTag.valueOf((float) bb.maxY));
		bbtag.add(FloatTag.valueOf((float) bb.maxZ));
		return bbtag;
	}

	@Nullable
	public static AABB readAABB(@Nullable ListTag bbtag) {
		if (bbtag == null || bbtag.isEmpty())
			return null;
		return new AABB(
			bbtag.getFloatOr(0, 0), bbtag.getFloatOr(1, 0), bbtag.getFloatOr(2, 0),
			bbtag.getFloatOr(3, 0), bbtag.getFloatOr(4, 0), bbtag.getFloatOr(5, 0)
		);
	}

	public static ListTag writeVec3i(Vec3i vec) {
		ListTag tag = new ListTag();
		tag.add(IntTag.valueOf(vec.getX()));
		tag.add(IntTag.valueOf(vec.getY()));
		tag.add(IntTag.valueOf(vec.getZ()));
		return tag;
	}

	public static Vec3i readVec3i(ListTag tag) {
		return new Vec3i(tag.getIntOr(0, 0), tag.getIntOr(1, 0), tag.getIntOr(2, 0));
	}

	public static void writeResourceLocation(CompoundTag nbt, String key, Identifier location) {
		nbt.putString(key, location.toString());
	}

	public static Identifier readResourceLocation(CompoundTag nbt, String key) {
		return Identifier.parse(nbt.getStringOr(key, "minecraft:empty"));
	}

	public static void writeIdentifier(CompoundTag nbt, String key, Identifier location) {
		nbt.putString(key, location.toString());
	}

	public static Identifier readIdentifier(CompoundTag nbt, String key) {
		return Identifier.parse(nbt.getStringOr(key, "minecraft:empty"));
	}

	public static Tag getINBT(CompoundTag nbt, String id) {
		Tag inbt = nbt.get(id);
		if (inbt != null)
			return inbt;
		return new CompoundTag();
	}

	public static CompoundTag intToCompound(int i) {
		CompoundTag compoundTag = new CompoundTag();
		compoundTag.putInt("V", i);
		return compoundTag;
	}

	public static int intFromCompound(CompoundTag compoundTag) {
		return compoundTag.getIntOr("V", 0);
	}

	public static String makeString(Enum<?> e) {
		return Lang.asId(e.name());
	}
}
