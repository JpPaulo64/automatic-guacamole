package dev.danceflow.mixin;

import dev.danceflow.client.ClientState;
import dev.danceflow.client.DanceAnimator;
import dev.danceflow.data.DanceDef;
import dev.danceflow.data.DanceFlowData;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Depois da animação normal do jogador, sobrescreve as poses com a dança ativa. */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void danceflow$applyDance(AvatarRenderState state, CallbackInfo ci) {
		ClientState.Remote remote = ClientState.forEntityId(state.id);
		if (remote == null || remote.dance().isEmpty()) {
			return;
		}
		DanceDef dance = DanceFlowData.dance(remote.dance());
		if (dance == null) {
			return;
		}
		DanceAnimator.apply((HumanoidModel<?>) (Object) this, dance, state.ageInTicks / 20.0F);
	}
}
