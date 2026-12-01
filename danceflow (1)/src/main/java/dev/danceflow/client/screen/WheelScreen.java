package dev.danceflow.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.danceflow.client.ClientState;
import dev.danceflow.client.DanceFlowClient;
import dev.danceflow.data.DanceDef;
import dev.danceflow.data.DanceFlowData;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Roda radial com as 8 danças favoritas.
 * Segure a tecla (G), aponte com o mouse e solte; ou aperte 1-8; ou clique.
 */
public class WheelScreen extends Screen {
	private static final int SLOTS = ClientState.MAX_FAVORITES;
	private static final int RING = 86;   // distância do centro até cada botão
	private static final int RADIUS = 30; // raio de cada botão
	private static final int DEAD_ZONE = 26;

	private double lastMouseX;
	private double lastMouseY;

	public WheelScreen() {
		super(Component.literal("Roda de danças"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int hoveredSlot(double mx, double my) {
		double dx = mx - this.width / 2.0;
		double dy = my - this.height / 2.0;
		if (Math.sqrt(dx * dx + dy * dy) < DEAD_ZONE) {
			return -1;
		}
		double a = Math.toDegrees(Math.atan2(dy, dx)) + 90.0 + 180.0 / SLOTS;
		a = ((a % 360.0) + 360.0) % 360.0;
		return (int) (a / (360.0 / SLOTS)) % SLOTS;
	}

	private DanceDef danceAt(int slot) {
		if (slot < 0 || slot >= ClientState.favorites.size()) {
			return null;
		}
		return DanceFlowData.dance(ClientState.favorites.get(slot));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		lastMouseX = mouseX;
		lastMouseY = mouseY;

		int cx = this.width / 2;
		int cy = this.height / 2;
		int hover = hoveredSlot(mouseX, mouseY);

		disc(g, cx, cy, RING + RADIUS + 10, 0x55000000);
		disc(g, cx, cy, DEAD_ZONE, 0xAA15151D);

		for (int i = 0; i < SLOTS; i++) {
			double ang = Math.toRadians(-90.0 + i * (360.0 / SLOTS));
			int sx = cx + (int) Math.round(Math.cos(ang) * RING);
			int sy = cy + (int) Math.round(Math.sin(ang) * RING);
			DanceDef d = danceAt(i);

			int base = d == null ? 0x6615151D : 0xDD1E1E28;
			if (i == hover && d != null) {
				int rc = DanceFlowData.rarityColor(d.rarity);
				int r = ((rc >> 16) & 0xFF) / 3 + 32;
				int gr = ((rc >> 8) & 0xFF) / 3 + 32;
				int b = (rc & 0xFF) / 3 + 32;
				base = 0xEE000000 | (r << 16) | (gr << 8) | b;
			}
			disc(g, sx, sy, RADIUS, base);
			if (d != null) {
				disc(g, sx, sy - RADIUS + 5, 3, DanceFlowData.rarityColor(d.rarity));
			}

			String num = String.valueOf(i + 1);
			g.drawString(this.font, num, sx - this.font.width(num) / 2, sy - 14, 0xFF8A8AA0, false);
			if (d != null) {
				String name = trim(d.name, RADIUS * 2 - 8);
				g.drawString(this.font, name, sx - this.font.width(name) / 2, sy - 3,
						ClientState.dance.equals(d.id) ? 0xFF66DD88 : 0xFFFFFFFF, false);
			} else {
				g.drawString(this.font, "—", sx - this.font.width("—") / 2, sy - 3, 0xFF55556A, false);
			}
		}

		// centro
		DanceDef hd = danceAt(hover);
		String title = hd != null ? hd.name : (ClientState.favorites.isEmpty() ? "Sem favoritas" : "Escolha");
		g.drawString(this.font, title, cx - this.font.width(title) / 2, cy - 4, 0xFFFFFFFF, false);

		String help = ClientState.favorites.isEmpty()
				? "Abra o menu (K) e favorite danças"
				: "Solte a tecla, clique ou aperte 1-8";
		g.drawString(this.font, help, cx - this.font.width(help) / 2, cy + RING + RADIUS + 18, 0xFFAAAABB, false);
	}

	private void select(int slot) {
		DanceDef d = danceAt(slot);
		if (d != null) {
			ClientState.playDance(ClientState.dance.equals(d.id) ? "" : d.id);
		}
		this.onClose();
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		int bound = KeyBindingHelper.getBoundKeyOf(DanceFlowClient.WHEEL_KEY).getValue();
		if (event.key() == bound) {
			select(hoveredSlot(lastMouseX, lastMouseY));
			return true;
		}
		return super.keyReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int k = event.key();
		if (k >= InputConstants.KEY_1 && k < InputConstants.KEY_1 + SLOTS) {
			select(k - InputConstants.KEY_1);
			return true;
		}
		if (k >= InputConstants.KEY_NUMPAD1 && k < InputConstants.KEY_NUMPAD1 + SLOTS) {
			select(k - InputConstants.KEY_NUMPAD1);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			select(hoveredSlot(event.x(), event.y()));
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	/** Círculo preenchido, desenhado com linhas horizontais. */
	private static void disc(GuiGraphics g, int cx, int cy, int r, int color) {
		for (int dy = -r; dy <= r; dy++) {
			int w = (int) Math.round(Math.sqrt((double) r * r - (double) dy * dy));
			g.fill(cx - w, cy + dy, cx + w, cy + dy + 1, color);
		}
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
