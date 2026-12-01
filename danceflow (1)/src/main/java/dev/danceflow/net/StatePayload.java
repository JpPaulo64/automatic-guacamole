package dev.danceflow.net;

import dev.danceflow.DanceFlow;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.UUID;

/** Servidor -> cliente: estado de um jogador (dança vazia = não está dançando). */
public record StatePayload(UUID player, String dance, List<String> cosmetics) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<StatePayload> TYPE =
			new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DanceFlow.MOD_ID, "state"));

	public static final StreamCodec<RegistryFriendlyByteBuf, StatePayload> CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, StatePayload::player,
			ByteBufCodecs.STRING_UTF8, StatePayload::dance,
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), StatePayload::cosmetics,
			StatePayload::new);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
