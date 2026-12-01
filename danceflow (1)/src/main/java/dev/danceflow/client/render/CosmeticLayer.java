package dev.danceflow.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.danceflow.DanceFlow;
import dev.danceflow.client.ClientState;
import dev.danceflow.data.CosmeticDef;
import dev.danceflow.data.DanceFlowData;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * Desenha os cosméticos como caixas coloridas presas às partes do corpo.
 * Sem modelos/texturas por item: tudo vem do cosmetics.json (e de config/danceflow/cosmetics).
 *
 * ATENÇÃO: este é o arquivo mais sensível a mudanças de API da 1.21.11 (renderização por "submit").
 * Se der erro de compilação, ele é o primeiro lugar para olhar (RenderTypes / submitCustomGeometry).
 */
public class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final Identifier WHITE =
			Identifier.fromNamespaceAndPath(DanceFlow.MOD_ID, "textures/misc/white.png");
	private static final int FULL_BRIGHT = 0xF000F0;

	public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int light,
					   AvatarRenderState state, float yRot, float xRot) {
		if (state.isInvisible) {
			return;
		}
		ClientState.Remote remote = ClientState.forEntityId(state.id);
		if (remote == null || remote.cosmetics().isEmpty()) {
			return;
		}

		PlayerModel model = this.getParentModel();
		float t = state.ageInTicks / 20.0F;

		for (String id : remote.cosmetics()) {
			CosmeticDef cosmetic = DanceFlowData.cosmetic(id);
			if (cosmetic == null) {
				continue;
			}
			for (CosmeticDef.Group group : cosmetic.groups) {
				pose.pushPose();
				partFor(model, group.attach).translateAndRotate(pose);

				float bob = group.bobAmp * (float) Math.sin(2 * Math.PI * group.bobHz * t);
				pose.translate(group.pivot[0] / 16.0F, (group.pivot[1] + bob) / 16.0F, group.pivot[2] / 16.0F);
				for (CosmeticDef.Rot r : group.rots) {
					float deg = r.base + r.spin * t
							+ r.amp * (float) Math.sin(2 * Math.PI * r.hz * t + Math.toRadians(r.phase));
					switch (r.axis) {
						case 'x' -> pose.mulPose(Axis.XP.rotationDegrees(deg));
						case 'z' -> pose.mulPose(Axis.ZP.rotationDegrees(deg));
						default -> pose.mulPose(Axis.YP.rotationDegrees(deg));
					}
				}
				pose.translate(-group.pivot[0] / 16.0F, -group.pivot[1] / 16.0F, -group.pivot[2] / 16.0F);

				final var boxes = group.boxes;
				collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE), (p, vc) -> {
					for (CosmeticDef.Box b : boxes) {
						drawBox(p, vc, b, b.glow ? FULL_BRIGHT : light);
					}
				});
				pose.popPose();
			}
		}
	}

	private static ModelPart partFor(PlayerModel m, String attach) {
		return switch (attach) {
			case "head" -> m.head;
			case "rightArm" -> m.rightArm;
			case "leftArm" -> m.leftArm;
			case "rightLeg" -> m.rightLeg;
			case "leftLeg" -> m.leftLeg;
			default -> m.body;
		};
	}

	private static void drawBox(PoseStack.Pose p, VertexConsumer vc, CosmeticDef.Box b, int light) {
		float x0 = b.x / 16.0F, y0 = b.y / 16.0F, z0 = b.z / 16.0F;
		float x1 = (b.x + b.w) / 16.0F, y1 = (b.y + b.h) / 16.0F, z1 = (b.z + b.d) / 16.0F;
		int c = b.color;

		quad(p, vc, c, light, 0, 0, -1, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0); // frente
		quad(p, vc, c, light, 0, 0, 1, x1, y1, z1, x0, y1, z1, x0, y0, z1, x1, y0, z1); // costas
		quad(p, vc, c, light, -1, 0, 0, x0, y1, z1, x0, y1, z0, x0, y0, z0, x0, y0, z1); // esquerda
		quad(p, vc, c, light, 1, 0, 0, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0); // direita
		quad(p, vc, c, light, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1); // topo (y para baixo)
		quad(p, vc, c, light, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0); // base
	}

	private static void quad(PoseStack.Pose p, VertexConsumer vc, int color, int light,
							 float nx, float ny, float nz,
							 float ax, float ay, float az, float bx, float by, float bz,
							 float cx, float cy, float cz, float dx, float dy, float dz) {
		vertex(p, vc, color, light, nx, ny, nz, ax, ay, az);
		vertex(p, vc, color, light, nx, ny, nz, bx, by, bz);
		vertex(p, vc, color, light, nx, ny, nz, cx, cy, cz);
		vertex(p, vc, color, light, nx, ny, nz, dx, dy, dz);
	}

	private static void vertex(PoseStack.Pose p, VertexConsumer vc, int color, int light,
							   float nx, float ny, float nz, float x, float y, float z) {
		vc.addVertex(p, x, y, z)
				.setColor(color)
				.setUv(0.5F, 0.5F)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(p, nx, ny, nz);
	}
}
