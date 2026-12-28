package paulevs.edenring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;

/** What the renderers of the Eden Ring need of the frame */
public record LevelView(ClientLevel world, Camera camera, PoseStack matrixStack, Matrix4f projectionMatrix, float tickDelta, Frustum frustum, MultiBufferSource consumers, boolean advancedTranslucency) {}
