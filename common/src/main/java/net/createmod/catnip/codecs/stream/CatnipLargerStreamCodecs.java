package net.createmod.catnip.codecs.stream;

import java.util.function.Function;

import com.mojang.datafixers.util.Function10;
import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.util.Function12;
import com.mojang.datafixers.util.Function13;
import com.mojang.datafixers.util.Function14;
import com.mojang.datafixers.util.Function15;
import com.mojang.datafixers.util.Function16;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.util.Function8;
import com.mojang.datafixers.util.Function9;

import dev.anvilcraft.lib.v2.codec.StreamCodecUtil;
import net.minecraft.network.codec.StreamCodec;

public interface CatnipLargerStreamCodecs {
	static <B, C, T1, T2, T3, T4, T5, T6, T7> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		Function7<T1, T2, T3, T4, T5, T6, T7, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		Function8<T1, T2, T3, T4, T5, T6, T7, T8, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
		Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8,
			codec9, getter9, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
		StreamCodec<? super B, T10> codec10, Function<C, T10> getter10,
		Function10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8,
			codec9, getter9, codec10, getter10, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
		StreamCodec<? super B, T10> codec10, Function<C, T10> getter10,
		StreamCodec<? super B, T11> codec11, Function<C, T11> getter11,
		Function11<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8,
			codec9, getter9, codec10, getter10, codec11, getter11, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
		StreamCodec<? super B, T10> codec10, Function<C, T10> getter10,
		StreamCodec<? super B, T11> codec11, Function<C, T11> getter11,
		StreamCodec<? super B, T12> codec12, Function<C, T12> getter12,
		Function12<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8,
			codec9, getter9, codec10, getter10, codec11, getter11, codec12, getter12, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
		StreamCodec<? super B, T10> codec10, Function<C, T10> getter10,
		StreamCodec<? super B, T11> codec11, Function<C, T11> getter11,
		StreamCodec<? super B, T12> codec12, Function<C, T12> getter12,
		StreamCodec<? super B, T13> codec13, Function<C, T13> getter13,
		Function13<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8,
			codec9, getter9, codec10, getter10, codec11, getter11, codec12, getter12,
			codec13, getter13, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
		StreamCodec<? super B, T10> codec10, Function<C, T10> getter10,
		StreamCodec<? super B, T11> codec11, Function<C, T11> getter11,
		StreamCodec<? super B, T12> codec12, Function<C, T12> getter12,
		StreamCodec<? super B, T13> codec13, Function<C, T13> getter13,
		StreamCodec<? super B, T14> codec14, Function<C, T14> getter14,
		Function14<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8,
			codec9, getter9, codec10, getter10, codec11, getter11, codec12, getter12,
			codec13, getter13, codec14, getter14, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
		StreamCodec<? super B, T10> codec10, Function<C, T10> getter10,
		StreamCodec<? super B, T11> codec11, Function<C, T11> getter11,
		StreamCodec<? super B, T12> codec12, Function<C, T12> getter12,
		StreamCodec<? super B, T13> codec13, Function<C, T13> getter13,
		StreamCodec<? super B, T14> codec14, Function<C, T14> getter14,
		StreamCodec<? super B, T15> codec15, Function<C, T15> getter15,
		Function15<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8,
			codec9, getter9, codec10, getter10, codec11, getter11, codec12, getter12,
			codec13, getter13, codec14, getter14, codec15, getter15, factory
		);
	}

	static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, T16> StreamCodec<B, C> composite(
		StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
		StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
		StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
		StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
		StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
		StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
		StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
		StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
		StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
		StreamCodec<? super B, T10> codec10, Function<C, T10> getter10,
		StreamCodec<? super B, T11> codec11, Function<C, T11> getter11,
		StreamCodec<? super B, T12> codec12, Function<C, T12> getter12,
		StreamCodec<? super B, T13> codec13, Function<C, T13> getter13,
		StreamCodec<? super B, T14> codec14, Function<C, T14> getter14,
		StreamCodec<? super B, T15> codec15, Function<C, T15> getter15,
		StreamCodec<? super B, T16> codec16, Function<C, T16> getter16,
		Function16<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12, T13, T14, T15, T16, C> factory
	) {
		return StreamCodecUtil.composite(
			codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
			codec5, getter5, codec6, getter6, codec7, getter7, codec8, getter8,
			codec9, getter9, codec10, getter10, codec11, getter11, codec12, getter12,
			codec13, getter13, codec14, getter14, codec15, getter15, codec16, getter16, factory
		);
	}
}
