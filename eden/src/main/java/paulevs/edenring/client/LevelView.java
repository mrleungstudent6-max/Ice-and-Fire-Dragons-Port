package paulevs.edenring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;

/** What the renderers of the Eden Ring need of the frame; each mod loader has its own events for it */
public record LevelView(Camera camera, PoseStack poseStack, Frustum frustum, MultiBufferSource buffers) {}
