package dev.danceflow.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Uma dança é só dados: para cada parte do corpo (head, body, rightArm, leftArm, rightLeg, leftLeg)
 * e cada canal (rx, ry, rz = rotação em graus; px, py, pz = deslocamento em pixels) há uma onda
 * [deslocamento, amplitude, frequência(Hz), fase(graus)].
 * Canais "rx_spin"/"ry_spin"/"rz_spin" = [base, graus por segundo] (giro contínuo).
 */
public final class DanceDef {
	public final String id;
	public final String name;
	public final String rarity;
	public final Map<String, Map<String, float[]>> parts = new HashMap<>();

	public DanceDef(JsonObject o) {
		this.id = o.get("id").getAsString();
		this.name = o.has("name") ? o.get("name").getAsString() : id;
		this.rarity = o.has("rarity") ? o.get("rarity").getAsString() : "common";
		if (o.has("parts")) {
			for (Map.Entry<String, JsonElement> part : o.getAsJsonObject("parts").entrySet()) {
				Map<String, float[]> channels = new HashMap<>();
				for (Map.Entry<String, JsonElement> ch : part.getValue().getAsJsonObject().entrySet()) {
					JsonArray arr = ch.getValue().getAsJsonArray();
					float[] v = new float[arr.size()];
					for (int i = 0; i < v.length; i++) {
						v[i] = arr.get(i).getAsFloat();
					}
					channels.put(ch.getKey(), v);
				}
				parts.put(part.getKey(), channels);
			}
		}
	}
}
