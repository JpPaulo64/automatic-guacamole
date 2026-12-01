package dev.danceflow.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Um cosmético é um conjunto de grupos de caixas coloridas presas a uma parte do corpo.
 * Coordenadas em pixels no espaço da parte (igual ao Blockbench: y para baixo, rosto em -z, costas em +z).
 */
public final class CosmeticDef {
	public static final class Box {
		public final float x, y, z, w, h, d;
		public final int color;
		public final boolean glow;

		Box(JsonObject o) {
			JsonArray b = o.getAsJsonArray("b");
			x = b.get(0).getAsFloat();
			y = b.get(1).getAsFloat();
			z = b.get(2).getAsFloat();
			w = b.get(3).getAsFloat();
			h = b.get(4).getAsFloat();
			d = b.get(5).getAsFloat();
			String c = o.has("c") ? o.get("c").getAsString() : "#FFFFFF";
			color = 0xFF000000 | (int) Long.parseLong(c.replace("#", ""), 16);
			glow = o.has("glow") && o.get("glow").getAsBoolean();
		}
	}

	public static final class Rot {
		public final char axis;
		public final float base, amp, hz, phase, spin;

		Rot(JsonObject o) {
			axis = o.has("axis") ? o.get("axis").getAsString().toLowerCase().charAt(0) : 'y';
			base = o.has("base") ? o.get("base").getAsFloat() : 0;
			amp = o.has("amp") ? o.get("amp").getAsFloat() : 0;
			hz = o.has("hz") ? o.get("hz").getAsFloat() : 1;
			phase = o.has("phase") ? o.get("phase").getAsFloat() : 0;
			spin = o.has("spin") ? o.get("spin").getAsFloat() : 0;
		}
	}

	public static final class Group {
		public final String attach;
		public final float[] pivot = new float[3];
		public final float bobAmp, bobHz;
		public final List<Box> boxes = new ArrayList<>();
		public final List<Rot> rots = new ArrayList<>();

		Group(JsonObject o) {
			attach = o.has("attach") ? o.get("attach").getAsString() : "body";
			if (o.has("pivot")) {
				JsonArray p = o.getAsJsonArray("pivot");
				for (int i = 0; i < 3; i++) {
					pivot[i] = p.get(i).getAsFloat();
				}
			}
			if (o.has("bob")) {
				JsonArray b = o.getAsJsonArray("bob");
				bobAmp = b.get(0).getAsFloat();
				bobHz = b.get(1).getAsFloat();
			} else {
				bobAmp = 0;
				bobHz = 1;
			}
			for (JsonElement e : o.getAsJsonArray("boxes")) {
				boxes.add(new Box(e.getAsJsonObject()));
			}
			if (o.has("rot")) {
				for (JsonElement e : o.getAsJsonArray("rot")) {
					rots.add(new Rot(e.getAsJsonObject()));
				}
			}
		}
	}

	public final String id;
	public final String name;
	public final String rarity;
	/** Cosméticos com o mesmo slot não podem ser usados juntos (ex.: dois chapéus). */
	public final String slot;
	public final List<Group> groups = new ArrayList<>();

	public CosmeticDef(JsonObject o) {
		id = o.get("id").getAsString();
		name = o.has("name") ? o.get("name").getAsString() : id;
		rarity = o.has("rarity") ? o.get("rarity").getAsString() : "common";
		slot = o.has("slot") ? o.get("slot").getAsString() : id;
		for (JsonElement e : o.getAsJsonArray("groups")) {
			groups.add(new Group(e.getAsJsonObject()));
		}
	}
}
