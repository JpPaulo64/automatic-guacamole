package dev.danceflow.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.danceflow.DanceFlow;
import dev.danceflow.client.screen.MenuScreen;
import dev.danceflow.client.screen.WheelScreen;
import dev.danceflow.data.DanceFlowData;
import dev.danceflow.net.StatePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class DanceFlowClient implements ClientModInitializer {
	public static KeyMapping MENU_KEY;
	public static KeyMapping WHEEL_KEY;

	@Override
	public void onInitializeClient() {
		DanceFlowData.load();
		Config.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(DanceFlow.MOD_ID, "main"));

		MENU_KEY = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.danceflow.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_K, category));
		WHEEL_KEY = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.danceflow.wheel", InputConstants.Type.KEYSYM, InputConstants.KEY_G, category));

		ClientTickEvents.END_CLIENT_TICK.register(DanceFlowClient::tick);

		ClientPlayNetworking.registerGlobalReceiver(StatePayload.TYPE, (payload, context) ->
				context.client().execute(() ->
						ClientState.setRemote(payload.player(), payload.dance(), payload.cosmetics())));

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			ClientState.clearRemote();
			ClientState.dance = "";
			ClientState.pushLocal();
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.clearRemote());
	}

	private static void tick(Minecraft client) {
		if (client.player == null) {
			return;
		}

		while (MENU_KEY.consumeClick()) {
			if (client.screen == null) {
				client.setScreen(new MenuScreen());
			}
		}
		while (WHEEL_KEY.consumeClick()) {
			if (client.screen == null) {
				client.setScreen(new WheelScreen());
			}
		}

		// Qualquer movimento cancela a dança.
		if (!ClientState.dance.isEmpty()) {
			var o = client.options;
			if (o.keyUp.isDown() || o.keyDown.isDown() || o.keyLeft.isDown()
					|| o.keyRight.isDown() || o.keyJump.isDown()) {
				ClientState.stopDance();
			}
		}
	}
}
