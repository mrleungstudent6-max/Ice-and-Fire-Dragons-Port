package paulevs.edenring.client.environment;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.culling.Frustum;
import paulevs.edenring.lib.Vector4f;

/** The fog and the view of this frame */
public final class EdenFog {
	public static Frustum frustum;

	private EdenFog() {}

	public static Vector4f color() {
		return new Vector4f(RenderSystem.getShaderFogColor());
	}
}
