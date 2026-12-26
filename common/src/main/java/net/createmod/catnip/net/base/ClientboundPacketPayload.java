package net.createmod.catnip.net.base;

import dev.anvilcraft.lib.v2.network.packet.IClientboundPacket;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

public interface ClientboundPacketPayload extends BasePacketPayload, IClientboundPacket {
	void handle(LocalPlayer player);

	@Override
	default void handleOnClient(Player player) {
		if (player instanceof LocalPlayer localPlayer) {
			handle(localPlayer);
		}
	}
}
