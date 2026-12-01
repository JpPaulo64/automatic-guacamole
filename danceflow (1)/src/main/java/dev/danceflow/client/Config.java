package dev.danceflow.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/** Salva cosméticos equipados e danças favoritas em config/danceflow.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private Config() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("danceflow.json");
	}

	public static void load() {
		Path f = file();
		if (!Files.exists(f)) {
			return;
		}
		try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
			JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
			ClientState.equipped = readList(o, "equipped", 24);
			ClientState.favorites = readList(o, "favorites", ClientState.MAX_FAVORITES);
		} catch (Exception e) {
			System.err.println("[DanceFlow] Não consegui ler a config: " + e);
		}
	}

	private static ArrayList<String> readList(JsonObject o, String key, int max) {
		ArrayList<String> out = new ArrayList<>();
		if (o.has(key)) {
			for (JsonElement e : o.getAsJsonArray(key)) {
				if (out.size() < max) {
					out.add(e.getAsString());
				}
			}
		}
		return out;
	}

	public static void save() {
		JsonObject o = new JsonObject();
		o.add("equipped", toArray(ClientState.equipped));
		o.add("favorites", toArray(ClientState.favorites));
		try {
			Files.writeString(file(), GSON.toJson(o), StandardCharsets.UTF_8);
		} catch (Exception e) {
			System.err.println("[DanceFlow] Não consegui salvar a config: " + e);
		}
	}

	private static JsonArray toArray(Iterable<String> items) {
		JsonArray a = new JsonArray();
		for (String s : items) {
			a.add(s);
		}
		return a;
	}
}
