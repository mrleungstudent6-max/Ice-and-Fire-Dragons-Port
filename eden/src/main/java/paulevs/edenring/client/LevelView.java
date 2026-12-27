package paulevs.edenring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import org.joml.Matrix4f;

/** What the renderers of the Eden Ring need of the frame; each mod loader has its own events for it */
public record LevelView(ClientLevel level, Camera camera, PoseStack poseStack, Matrix4f modelView, Matrix4f projection, float partialTick, Frustum frustum, MultiBufferSource buffers) {}
