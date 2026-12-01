package dev.danceflow.client.screen;

import dev.danceflow.client.ClientState;
import dev.danceflow.data.CosmeticDef;
import dev.danceflow.data.DanceDef;
import dev.danceflow.data.DanceFlowData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Menu principal: abas Cosméticos / Danças, cartões clicáveis e pré-visualização do jogador. */
public class MenuScreen extends Screen {
	private static final int CARD_W = 100;
	private static final int CARD_H = 40;
	private static final int GAP = 4;

	private static final int BG = 0xE0101016;
	private static final int CARD = 0xFF1E1E28;
	private static final int CARD_HOVER = 0xFF2E2E40;
	private static final int ACCENT = 0xFFE23B3B;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GRAY = 0xFF9A9AAA;

	private int tab = 0; // 0 = cosméticos, 1 = danças
	private int scroll = 0;

	public MenuScreen() {
		super(Component.literal("DanceFlow"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	// ---------- layout ----------
	private int pw() {
		return Math.min(this.width - 16, 460);
	}

	private int ph() {
		return Math.min(this.height - 16, 280);
	}

	private int px() {
		return (this.width - pw()) / 2;
	}

	private int py() {
		return (this.height - ph()) / 2;
	}

	private int gridX() {
		return px() + 124;
	}

	private int gridY() {
		return py() + 34;
	}

	private int gridW() {
		return pw() - 124 - 8;
	}

	private int gridH() {
		return ph() - 34 - 34;
	}

	private int cols() {
		return Math.max(1, (gridW() + GAP) / (CARD_W + GAP));
	}

	private List<String> ids() {
		List<String> out = new ArrayList<>();
		if (tab == 0) {
			for (CosmeticDef c : DanceFlowData.cosmetics()) {
				out.add(c.id);
			}
		} else {
			for (DanceDef d : DanceFlowData.dances()) {
				out.add(d.id);
			}
		}
		return out;
	}

	private int maxScroll() {
		int rows = (ids().size() + cols() - 1) / cols();
		return Math.max(0, rows * (CARD_H + GAP) - gridH());
	}

	// ---------- desenho ----------
	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);

		int x = px(), y = py(), w = pw(), h = ph();
		g.fill(x, y, x + w, y + h, BG);
		g.renderOutline(x, y, w, h, 0xFF3A3A4A);

		text(g, "DanceFlow", x + 10, y + 10, ACCENT);

		// abas
		drawTab(g, 0, "Cosméticos", x + 124, y + 8, mouseX, mouseY);
		drawTab(g, 1, "Danças", x + 124 + 86, y + 8, mouseX, mouseY);

		// pré-visualização do jogador
		if (this.minecraft != null && this.minecraft.player != null) {
			InventoryScreen.renderEntityInInventoryFollowsMouse(g,
					x + 8, y + 30, x + 116, y + ph() - 70, 52, 0.0625F,
					(float) mouseX, (float) mouseY, this.minecraft.player);
		}

		// botão parar dança
		int bx = x + 10, by = y + h - 62, bw = 100, bh = 16;
		boolean hoverStop = in(mouseX, mouseY, bx, by, bw, bh);
		g.fill(bx, by, bx + bw, by + bh, hoverStop ? CARD_HOVER : CARD);
		g.renderOutline(bx, by, bw, bh, ClientState.dance.isEmpty() ? 0xFF3A3A4A : ACCENT);
		center(g, "Parar dança", bx + bw / 2, by + 4, WHITE);

		// favoritos (roda)
		text(g, "Roda (tecla G):", x + 10, y + h - 40, GRAY);
		for (int i = 0; i < ClientState.MAX_FAVORITES; i++) {
			int sx = x + 10 + i * 12, sy = y + h - 28;
			boolean filled = i < ClientState.favorites.size();
			g.fill(sx, sy, sx + 10, sy + 10, filled ? 0xFF2E2E40 : 0xFF17171F);
			if (filled) {
				DanceDef d = DanceFlowData.dance(ClientState.favorites.get(i));
				g.renderOutline(sx, sy, 10, 10, d == null ? GRAY : DanceFlowData.rarityColor(d.rarity));
			}
			center(g, String.valueOf(i + 1), sx + 5, sy + 1, filled ? WHITE : 0xFF55556A);
		}

		// dica
		String hint = tab == 0
				? "Clique: equipar/tirar"
				: "Clique: favoritar  |  Direito: testar";
		text(g, hint, gridX(), y + h - 22, GRAY);

		// grade com scroll
		scroll = Math.max(0, Math.min(scroll, maxScroll()));
		g.enableScissor(gridX(), gridY(), gridX() + gridW(), gridY() + gridH());
		List<String> ids = ids();
		int cols = cols();
		for (int i = 0; i < ids.size(); i++) {
			int cx = gridX() + (i % cols) * (CARD_W + GAP);
			int cy = gridY() + (i / cols) * (CARD_H + GAP) - scroll;
			if (cy + CARD_H < gridY() || cy > gridY() + gridH()) {
				continue;
			}
			drawCard(g, ids.get(i), cx, cy, mouseX, mouseY);
		}
		g.disableScissor();

		if (maxScroll() > 0) {
			int barH = Math.max(16, gridH() * gridH() / (gridH() + maxScroll()));
			int barY = gridY() + (gridH() - barH) * scroll / maxScroll();
			g.fill(gridX() + gridW() + 2, barY, gridX() + gridW() + 4, barY + barH, 0xFF55556A);
		}
	}

	private void drawTab(GuiGraphics g, int index, String label, int x, int y, int mx, int my) {
		boolean active = tab == index;
		boolean hover = in(mx, my, x, y, 80, 16);
		g.fill(x, y, x + 80, y + 16, active ? 0xFF2E2E40 : (hover ? 0xFF24242F : CARD));
		if (active) {
			g.fill(x, y + 14, x + 80, y + 16, ACCENT);
		}
		center(g, label, x + 40, y + 4, active ? WHITE : GRAY);
	}

	private void drawCard(GuiGraphics g, String id, int x, int y, int mx, int my) {
		String name;
		String rarity;
		boolean on;
		String status;
		if (tab == 0) {
			CosmeticDef c = DanceFlowData.cosmetic(id);
			if (c == null) {
				return;
			}
			name = c.name;
			rarity = c.rarity;
			on = ClientState.equipped.contains(id);
			status = on ? "Equipado" : "";
		} else {
			DanceDef d = DanceFlowData.dance(id);
			if (d == null) {
				return;
			}
			name = d.name;
			rarity = d.rarity;
			on = ClientState.isFavorite(id);
			int idx = ClientState.favorites.indexOf(id);
			status = ClientState.dance.equals(id) ? "Dançando!" : (on ? "Favorita #" + (idx + 1) : "");
		}
		int rc = DanceFlowData.rarityColor(rarity);
		boolean hover = in(mx, my, x, y, CARD_W, CARD_H)
				&& in(mx, my, gridX(), gridY(), gridW(), gridH());
		g.fill(x, y, x + CARD_W, y + CARD_H, hover ? CARD_HOVER : CARD);
		g.fill(x, y, x + 3, y + CARD_H, rc);
		if (on) {
			g.renderOutline(x, y, CARD_W, CARD_H, rc);
		}
		text(g, trim(name, CARD_W - 12), x + 8, y + 7, WHITE);
		text(g, DanceFlowData.rarityLabel(rarity), x + 8, y + 19, rc);
		if (!status.isEmpty()) {
			text(g, status, x + 8, y + 29, 0xFF66DD88);
		}
	}

	// ---------- entrada ----------
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		int button = event.button();

		int x = px(), y = py();
		if (in(mx, my, x + 124, y + 8, 80, 16)) {
			tab = 0;
			scroll = 0;
			return true;
		}
		if (in(mx, my, x + 124 + 86, y + 8, 80, 16)) {
			tab = 1;
			scroll = 0;
			return true;
		}
		if (in(mx, my, x + 10, y + ph() - 62, 100, 16)) {
			ClientState.stopDance();
			return true;
		}

		if (in(mx, my, gridX(), gridY(), gridW(), gridH())) {
			List<String> ids = ids();
			int cols = cols();
			for (int i = 0; i < ids.size(); i++) {
				int cx = gridX() + (i % cols) * (CARD_W + GAP);
				int cy = gridY() + (i / cols) * (CARD_H + GAP) - scroll;
				if (in(mx, my, cx, cy, CARD_W, CARD_H)) {
					onCardClicked(ids.get(i), button);
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	private void onCardClicked(String id, int button) {
		if (tab == 0) {
			toggleCosmetic(id);
		} else if (button == 1) {
			ClientState.playDance(ClientState.dance.equals(id) ? "" : id);
		} else {
			ClientState.toggleFavorite(id);
		}
	}

	private void toggleCosmetic(String id) {
		List<String> list = new ArrayList<>(ClientState.equipped);
		if (list.remove(id)) {
			ClientState.equipped = list;
			ClientState.pushLocal();
			return;
		}
		CosmeticDef added = DanceFlowData.cosmetic(id);
		if (added == null) {
			return;
		}
		// só um item por slot (ex.: um chapéu de cada vez)
		list.removeIf(other -> {
			CosmeticDef o = DanceFlowData.cosmetic(other);
			return o != null && o.slot.equals(added.slot);
		});
		list.add(id);
		ClientState.equipped = list;
		ClientState.pushLocal();
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (scrollY * 20)));
		return true;
	}

	// ---------- helpers ----------
	private static boolean in(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private void text(GuiGraphics g, String s, int x, int y, int color) {
		g.drawString(this.font, s, x, y, color, false);
	}

	private void center(GuiGraphics g, String s, int cx, int y, int color) {
		g.drawString(this.font, s, cx - this.font.width(s) / 2, y, color, false);
	}

	private String trim(String s, int maxWidth) {
		if (this.font.width(s) <= maxWidth) {
			return s;
		}
		String t = s;
		while (t.length() > 1 && this.font.width(t + "…") > maxWidth) {
			t = t.substring(0, t.length() - 1);
		}
		return t + "…";
	}
}
