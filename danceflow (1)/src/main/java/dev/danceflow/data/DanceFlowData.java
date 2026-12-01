package dev.danceflow.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Carrega danças e cosméticos do próprio .jar e também da pasta config/danceflow/
 * (dances/*.json e cosmetics/*.json) - dá para adicionar itens novos sem recompilar o mod.
 */
public final class DanceFlowData {
	private static final Map<String, DanceDef> DANCES = new LinkedHashMap<>();
	private static final Map<String, CosmeticDef> COSMETICS = new LinkedHashMap<>();

	private DanceFlowData() {
	}

	public static void load() {
		DANCES.clear();
		COSMETICS.clear();

		readBuiltIn("/assets/danceflow/data/dances.json", true);
		readBuiltIn("/assets/danceflow/data/cosmetics.json", false);

		Path base = FabricLoader.getInstance().getConfigDir().resolve("danceflow");
		readFolder(base.resolve("dances"), true);
		readFolder(base.resolve("cosmetics"), false);
	}

	private static void readBuiltIn(String resource, boolean dances) {
		try (InputStream in = DanceFlowData.class.getResourceAsStream(resource)) {
			if (in == null) {
				return;
			}
			try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
				accept(JsonParser.parseReader(r), dances);
			}
		} catch (Exception e) {
			System.err.println("[DanceFlow] Erro lendo " + resource + ": " + e);
		}
	}

	private static void readFolder(Path dir, boolean dances) {
		if (!Files.isDirectory(dir)) {
			return;
		}
		try (Stream<Path> files = Files.list(dir)) {
			for (Path p : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".json"))::iterator) {
				try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
					accept(JsonParser.parseReader(r), dances);
				} catch (Exception e) {
					System.err.println("[DanceFlow] Erro lendo " + p + ": " + e);
				}
			}
		} catch (Exception e) {
			System.err.println("[DanceFlow] Erro listando " + dir + ": " + e);
		}
	}

	private static void accept(JsonElement root, boolean dances) {
		List<JsonObject> objs = new ArrayList<>();
		if (root.isJsonArray()) {
			root.getAsJsonArray().forEach(e -> objs.add(e.getAsJsonObject()));
		} else if (root.isJsonObject()) {
			objs.add(root.getAsJsonObject());
		}
		for (JsonObject o : objs) {
			try {
				if (dances) {
					DanceDef d = new DanceDef(o);
					DANCES.put(d.id, d);
				} else {
					CosmeticDef c = new CosmeticDef(o);
					COSMETICS.put(c.id, c);
				}
			} catch (Exception e) {
				System.err.println("[DanceFlow] Item inválido ignorado: " + e);
			}
		}
	}

	public static DanceDef dance(String id) {
		return DANCES.get(id);
	}

	public static CosmeticDef cosmetic(String id) {
		return COSMETICS.get(id);
	}

	public static List<DanceDef> dances() {
		return new ArrayList<>(DANCES.values());
	}

	public static List<CosmeticDef> cosmetics() {
		return new ArrayList<>(COSMETICS.values());
	}

	public static int rarityColor(String rarity) {
		return switch (rarity) {
			case "rare" -> 0xFF55AAFF;
			case "epic" -> 0xFFB066FF;
			case "legendary" -> 0xFFFFAA00;
			default -> 0xFFB0B0B0;
		};
	}

	public static String rarityLabel(String rarity) {
		return switch (rarity) {
			case "rare" -> "Raro";
			case "epic" -> "Épico";
			case "legendary" -> "Lendário";
			default -> "Comum";
		};
	}
}
