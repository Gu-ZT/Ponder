package net.createmod.catnip.net.base;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class CatnipPacketRegistry {
	private static final List<CatnipPacketRegistry> REGISTRIES = new CopyOnWriteArrayList<>();

	public final String modId;
	public final String networkVersion;

	private final List<PacketType<?>> packets = new ArrayList<>();
	public final List<PacketType<?>> packetsView = Collections.unmodifiableList(packets);
	private boolean registeredOnBus = false;

	public CatnipPacketRegistry(String modId, String networkVersion) {
		this.modId = modId;
		this.networkVersion = networkVersion;
	}

	public CatnipPacketRegistry(String modId, int networkVersion) {
		this(modId, String.valueOf(networkVersion));
	}

	public <T extends BasePacketPayload> void registerPacket(PacketType<T> packet) {
		packets.add(packet);
	}

	public void registerAllPackets() {
		if (!REGISTRIES.contains(this)) {
			REGISTRIES.add(this);
		}
		CatnipServices.NETWORK.registerPackets(this);
	}

	public void registerInto(RegisterPayloadHandlersEvent event) {
		if (registeredOnBus) {
			return;
		}
		registeredOnBus = true;
		PayloadRegistrar registrar = event.registrar(modId).versioned(networkVersion);
		for (PacketType<?> packet : packets) {
			registerSingle(registrar, packet);
		}
	}

	public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
		for (CatnipPacketRegistry registry : REGISTRIES) {
			registry.registerInto(event);
		}
	}

	public static <T extends BasePacketPayload> void registerSingle(PayloadRegistrar registrar, PacketType<T> packet) {
		boolean clientbound = ClientboundPacketPayload.class.isAssignableFrom(packet.clazz());
		boolean serverbound = ServerboundPacketPayload.class.isAssignableFrom(packet.clazz());

		if (clientbound && serverbound) {
			registrar.playBidirectional(
				packet.type(),
				packet.codec(),
				(payload, ctx) -> ((ClientboundPacketPayload) payload).clientHandler(ctx),
				(payload, ctx) -> ((ServerboundPacketPayload) payload).serverHandler(ctx)
			);
		} else if (clientbound) {
			registrar.playToClient(
				packet.type(),
				packet.codec(),
				(payload, ctx) -> ((ClientboundPacketPayload) payload).clientHandler(ctx)
			);
		} else if (serverbound) {
			registrar.playToServer(
				packet.type(),
				packet.codec(),
				(payload, ctx) -> ((ServerboundPacketPayload) payload).serverHandler(ctx)
			);
		}
	}

	public record PacketType<T extends BasePacketPayload>(
		CustomPacketPayload.Type<T> type,
		Class<T> clazz,
		StreamCodec<? super RegistryFriendlyByteBuf, T> codec
	) {}
}
