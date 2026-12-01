package dev.danceflow.client;

import dev.danceflow.net.SetStatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Estado no cliente: o seu próprio (salvo em config) e o dos outros jogadores que têm o mod. */
public final class ClientState {
	public record Remote(String dance, List<String> cosmetics) {
	}

	public static final int MAX_FAVORITES = 8;

	private static final Map<UUID, Remote> REMOTE = new ConcurrentHashMap<>();

	public static String dance = "";
	public static List<String> equipped = new ArrayList<>();
	public static List<String> favorites = new ArrayList<>();

	private ClientState() {
	}

	/** Usado pelos mixins de renderização: acha o estado pelo id da entidade. */
	public static Remote forEntityId(int entityId) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			return null;
		}
		Entity e = mc.level.getEntity(entityId);
		return e == null ? null : REMOTE.get(e.getUUID());
	}

	public static void setRemote(UUID player, String dance, List<String> cosmetics) {
		if ((dance == null || dance.isEmpty()) && (cosmetics == null || cosmetics.isEmpty())) {
			REMOTE.remove(player);
		} else {
			REMOTE.put(player, new Remote(dance == null ? "" : dance, cosmetics == null ? List.of() : List.copyOf(cosmetics)));
		}
	}

	public static void clearRemote() {
		REMOTE.clear();
	}

	/** Aplica o estado local imediatamente (você sempre se vê) e avisa o servidor, se ele tiver o mod. */
	public static void pushLocal() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) {
			setRemote(mc.player.getUUID(), dance, equipped);
			if (ClientPlayNetworking.canSend(SetStatePayload.TYPE)) {
				ClientPlayNetworking.send(new SetStatePayload(dance, List.copyOf(equipped)));
			}
		}
		Config.save();
	}

	public static void playDance(String id) {
		dance = id == null ? "" : id;
		pushLocal();
	}

	public static void stopDance() {
		if (!dance.isEmpty()) {
			playDance("");
		}
	}

	public static boolean isFavorite(String id) {
		return favorites.contains(id);
	}

	public static void toggleFavorite(String id) {
		if (!favorites.remove(id) && favorites.size() < MAX_FAVORITES) {
			favorites.add(id);
		}
		Config.save();
	}
}
