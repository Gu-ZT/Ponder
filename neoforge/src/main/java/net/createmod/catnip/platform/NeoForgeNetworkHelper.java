package net.createmod.catnip.platform;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import net.createmod.catnip.net.base.CatnipPacketRegistry;
import net.createmod.catnip.platform.services.NetworkHelper;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class NeoForgeNetworkHelper implements NetworkHelper {
	@ApiStatus.Internal
	@Override
	public void registerPackets(CatnipPacketRegistry packetRegistry) {
		ModList.get().getModContainerById(packetRegistry.modId).ifPresent((ModContainer container) -> {
			IEventBus bus = container.getEventBus();
			if (bus != null) {
				bus.addListener((RegisterPayloadHandlersEvent e) -> packetRegistry.registerInto(e));
			}
		});
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		ClientPacketDistributor.sendToServer(payload);
	}

	@Override
	public void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayer(player, payload);
	}

	@Override
	public void sendToAllClients(CustomPacketPayload payload) {
		PacketDistributor.sendToAllPlayers(payload);
	}

	@Override
	public void sendToClientsTrackingAndSelf(Entity entity, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload);
	}

	@Override
	public void sendToClientsTrackingEntity(Entity entity, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
	}

	@Override
	public void sendToClientsTrackingChunk(ServerLevel serverLevel, ChunkPos chunk, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingChunk(serverLevel, chunk, payload);
	}

	@Override
	public void sendToClientsAround(ServerLevel serverLevel, @Nullable ServerPlayer excluded, Vec3 pos, double radius, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersNear(serverLevel, excluded, pos.x(), pos.y(), pos.z(), radius, payload);
	}
}
