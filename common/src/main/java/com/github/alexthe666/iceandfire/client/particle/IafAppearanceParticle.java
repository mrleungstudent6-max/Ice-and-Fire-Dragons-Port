package com.github.alexthe666.iceandfire.client.particle;

import com.github.alexthe666.iceandfire.client.render.IafBufferSource;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.MultiBufferSource;
import org.jetbrains.annotations.NotNull;

/** A mob model in front of the camera (the ghost's scare, the siren's charm), like vanilla's elder guardian */
public abstract class IafAppearanceParticle extends Particle {
    protected IafAppearanceParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    @Override
    public void render(@NotNull VertexConsumer consumer, @NotNull Camera camera, float partialTicks) {
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        IafBufferSource recorder = new IafBufferSource();
        this.renderAppearance(recorder, camera, partialTicks);
        recorder.submit(buffers);
        buffers.endBatch();
        // endBatch leaves the state of the model's render type, the custom particles after this one are drawn with it:
        // back to what ParticleEngine.render and CUSTOM.begin set
        RenderSystem.setShader(CoreShaders.PARTICLE);
        Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    /** Draws the model (camera space, 1.21.1's render) into the recorder */
    protected abstract void renderAppearance(IafBufferSource buffers, Camera camera, float partialTicks);
}
