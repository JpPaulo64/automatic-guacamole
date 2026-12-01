package dev.danceflow.net;

import dev.danceflow.DanceFlow;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Cliente -> servidor: "esta é a minha dança atual e os meus cosméticos". */
public record SetStatePayload(String dance, List<String> cosmetics) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SetStatePayload> TYPE =
			new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DanceFlow.MOD_ID, "set_state"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SetStatePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, SetStatePayload::dance,
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SetStatePayload::cosmetics,
			SetStatePayload::new);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	/** O servidor nunca confia no cliente: limita tamanhos. */
	public SetStatePayload sanitized() {
		String d = dance == null || dance.length() > 64 ? "" : dance;
		List<String> list = new ArrayList<>();
		if (cosmetics != null) {
			for (String c : cosmetics) {
				if (c != null && c.length() <= 64 && list.size() < 24) {
					list.add(c);
				}
			}
		}
		return new SetStatePayload(d, List.copyOf(list));
	}
}
