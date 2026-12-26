package net.createmod.catnip.net.base;

import dev.anvilcraft.lib.v2.network.packet.IServerboundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public interface ServerboundPacketPayload extends BasePacketPayload, IServerboundPacket {
	void handle(ServerPlayer player);

	@Override
	default void handleOnServer(Player player) {
		if (player instanceof ServerPlayer serverPlayer) {
			handle(serverPlayer);
		}
	}
}
