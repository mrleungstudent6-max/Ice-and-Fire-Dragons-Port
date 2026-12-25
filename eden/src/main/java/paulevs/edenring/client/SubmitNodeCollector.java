package paulevs.edenring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** Draws at once what the newer versions of the game collect first, so that the renderers stay the same */
public record SubmitNodeCollector(MultiBufferSource buffers) {
	@FunctionalInterface
	public interface CustomGeometryRenderer {
		void render(PoseStack.Pose pose, VertexConsumer consumer);
	}

	public void submitCustomGeometry(PoseStack poseStack, RenderType type, CustomGeometryRenderer renderer) {
		renderer.render(poseStack.last(), buffers.getBuffer(type));
	}
}
