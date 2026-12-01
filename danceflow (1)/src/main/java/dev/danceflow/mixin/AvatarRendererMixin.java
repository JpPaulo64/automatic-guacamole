package dev.danceflow.mixin;

import dev.danceflow.client.render.CosmeticLayer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adiciona a camada de cosméticos ao renderizador de jogadores. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {

	@Shadow
	protected abstract boolean addLayer(RenderLayer<AvatarRenderState, PlayerModel> layer);

	@SuppressWarnings("unchecked")
	@Inject(method = "<init>", at = @At("TAIL"))
	private void danceflow$addCosmeticLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
		this.addLayer(new CosmeticLayer((RenderLayerParent<AvatarRenderState, PlayerModel>) (Object) this));
	}
}
