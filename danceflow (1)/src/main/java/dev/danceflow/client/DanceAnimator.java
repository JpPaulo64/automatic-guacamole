package dev.danceflow.client;

import dev.danceflow.data.DanceDef;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

import java.util.Map;

/** Aplica uma dança (dados) nas partes do modelo do jogador. t = tempo em segundos. */
public final class DanceAnimator {
	private DanceAnimator() {
	}

	public static void apply(HumanoidModel<?> m, DanceDef d, float t) {
		part(m.head, d.parts.get("head"), t);
		part(m.body, d.parts.get("body"), t);
		part(m.rightArm, d.parts.get("rightArm"), t);
		part(m.leftArm, d.parts.get("leftArm"), t);
		part(m.rightLeg, d.parts.get("rightLeg"), t);
		part(m.leftLeg, d.parts.get("leftLeg"), t);
	}

	private static void part(ModelPart p, Map<String, float[]> ch, float t) {
		if (ch == null) {
			return;
		}
		float rx = rot(ch, "rx", t, Float.NaN);
		float ry = rot(ch, "ry", t, Float.NaN);
		float rz = rot(ch, "rz", t, Float.NaN);
		if (!Float.isNaN(rx)) {
			p.xRot = rx;
		}
		if (!Float.isNaN(ry)) {
			p.yRot = ry;
		}
		if (!Float.isNaN(rz)) {
			p.zRot = rz;
		}
		p.x += wave(ch.get("px"), t);
		p.y += wave(ch.get("py"), t);
		p.z += wave(ch.get("pz"), t);
	}

	/** Retorna a rotação em radianos, ou def se o canal não existe. */
	private static float rot(Map<String, float[]> ch, String axis, float t, float def) {
		float[] w = ch.get(axis);
		if (w != null) {
			return (float) Math.toRadians(wave(w, t));
		}
		float[] s = ch.get(axis + "_spin");
		if (s != null && s.length >= 2) {
			return (float) Math.toRadians(s[0] + s[1] * t);
		}
		return def;
	}

	/** [deslocamento, amplitude, frequência Hz, fase em graus] */
	private static float wave(float[] c, float t) {
		if (c == null || c.length == 0) {
			return 0;
		}
		float offset = c[0];
		float amp = c.length > 1 ? c[1] : 0;
		float hz = c.length > 2 ? c[2] : 1;
		float phase = c.length > 3 ? c[3] : 0;
		return offset + amp * (float) Math.sin(2 * Math.PI * hz * t + Math.toRadians(phase));
	}
}
