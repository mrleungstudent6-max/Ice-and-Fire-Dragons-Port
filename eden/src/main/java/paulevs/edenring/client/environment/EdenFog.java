package paulevs.edenring.client.environment;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import org.joml.Vector4f;

/** The fog and the view of this frame, which the camera state of 26.x carries */
public final class EdenFog {
	public static Vector4f color = new Vector4f(1.0F);
	public static Frustum frustum;

	private EdenFog() {}

	/** Where the fog at the edge of the view distance is closed */
	public static float end() {
		return Minecraft.getInstance().options.getEffectiveRenderDistance() * 16.0F;
	}
}
