package dev.danceflow;

import dev.danceflow.net.SetStatePayload;
import dev.danceflow.net.StatePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Parte comum (roda no cliente e no servidor).
 * O servidor só repassa o estado (dança + cosméticos) entre quem tem o mod instalado.
 */
public class DanceFlow implements ModInitializer {
	public static final String MOD_ID = "danceflow";

	private static final Map<UUID, SetStatePayload> STATES = new ConcurrentHashMap<>();

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(SetStatePayload.TYPE, SetStatePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(StatePayload.TYPE, StatePayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(SetStatePayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			SetStatePayload clean = payload.sanitized();
			STATES.put(player.getUUID(), clean);
			broadcast(context.server(), new StatePayload(player.getUUID(), clean.dance(), clean.cosmetics()));
		});

		// Quem entra recebe o estado de todo mundo que já está online.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer joiner = handler.player;
			for (Map.Entry<UUID, SetStatePayload> e : STATES.entrySet()) {
				if (ServerPlayNetworking.canSend(joiner, StatePayload.TYPE)) {
					ServerPlayNetworking.send(joiner,
							new StatePayload(e.getKey(), e.getValue().dance(), e.getValue().cosmetics()));
				}
			}
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			UUID id = handler.player.getUUID();
			if (STATES.remove(id) != null) {
				broadcast(server, new StatePayload(id, "", List.of()));
			}
		});

		ServerLifecycleEvents.SERVER_STOPPED.register(server -> STATES.clear());
	}

	private static void broadcast(MinecraftServer server, StatePayload payload) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (ServerPlayNetworking.canSend(p, StatePayload.TYPE)) {
				ServerPlayNetworking.send(p, payload);
			}
		}
	}
}
