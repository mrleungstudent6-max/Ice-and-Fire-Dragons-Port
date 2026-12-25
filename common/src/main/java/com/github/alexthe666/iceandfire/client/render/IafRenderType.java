package com.github.alexthe666.iceandfire.client.render;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.render.tile.RenderDreadPortal;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;

import java.util.function.Function;

/**
 * The mod's render types on 26.x pipelines (1.21.1 built them from render state shards): the ghost's blending, the
 * stone crack overlay and the Dreadlands portal shader; the rest are vanilla types with the same shader and states.
 */
public final class IafRenderType {

    private static final ResourceLocation STONE_TEXTURE = ResourceLocation.parse("textures/block/stone.png");

    /** The vanilla entity pipeline (cutout, no cull) with the uniforms of vanilla's entity snippet */
    private static RenderPipeline.Builder entity(String location) {
        return RenderPipeline.builder()
            .withUniform("ModelViewMat", UniformType.MATRIX4X4)
            .withUniform("ProjMat", UniformType.MATRIX4X4)
            .withUniform("ColorModulator", UniformType.VEC4)
            .withUniform("FogStart", UniformType.FLOAT)
            .withUniform("FogEnd", UniformType.FLOAT)
            .withUniform("FogShape", UniformType.INT)
            .withUniform("FogColor", UniformType.VEC4)
            .withUniform("Light0_Direction", UniformType.VEC3)
            .withUniform("Light1_Direction", UniformType.VEC3)
            .withLocation(id(location))
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withSampler("Sampler0")
            .withSampler("Sampler1")
            .withSampler("Sampler2")
            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS)
            .withCull(false);
    }

    /** The ghost: premultiplied blending (ONE, ONE_MINUS_SRC_ALPHA) as the original's ghost transparency */
    private static final RenderPipeline GHOST_PIPELINE = entity("pipeline/ghost")
        .withBlend(new BlendFunction(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA))
        .build();
    /** The crack overlay of a stone statue: translucent, only where the statue already is (equal depth) */
    private static final RenderPipeline STONE_CRACK_PIPELINE = entity("pipeline/stone_crack")
        .withBlend(BlendFunction.TRANSLUCENT)
        .withDepthTestFunction(DepthTestFunction.EQUAL_DEPTH_TEST)
        .withDepthWrite(false)
        .build();
    /** The Dreadlands portal: assets/iceandfire/shaders/core/rendertype_dread_portal.* (5 layers as the original) */
    private static final RenderPipeline DREAD_PORTAL_PIPELINE = RenderPipeline.builder()
        .withUniform("ModelViewMat", UniformType.MATRIX4X4)
        .withUniform("ProjMat", UniformType.MATRIX4X4)
        .withUniform("GameTime", UniformType.FLOAT)
        .withLocation(id("pipeline/dread_portal"))
        .withVertexShader(id("core/rendertype_dread_portal"))
        .withFragmentShader(id("core/rendertype_dread_portal"))
        .withShaderDefine("PORTAL_LAYERS", 5)
        .withSampler("Sampler0")
        .withSampler("Sampler1")
        .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
        .build();

    private static final RenderType DREADLANDS_PORTAL = RenderType.create("dreadlands_portal", 1536, false, false, DREAD_PORTAL_PIPELINE,
        RenderType.CompositeState.builder().setTextureState(RenderStateShard.MultiTextureStateShard.builder()
            .add(RenderDreadPortal.DREAD_PORTAL_BACKGROUND, false, false)
            .add(RenderDreadPortal.DREAD_PORTAL, false, false)
            .build()).createCompositeState(false));

    private static final Function<ResourceLocation, RenderType> GHOST = Util.memoize(texture -> entity("ghost_iaf", GHOST_PIPELINE, texture));
    private static final Function<ResourceLocation, RenderType> STONE_CRACK = Util.memoize(texture -> entity("stone_entity_type_crack", STONE_CRACK_PIPELINE, texture));

    /** A translucent entity type (texture, lightmap, overlay) on a pipeline of the mod */
    private static RenderType entity(String name, RenderPipeline pipeline, ResourceLocation texture) {
        return RenderType.create(name, 1536, false, true, pipeline, RenderType.CompositeState.builder()
            .setTextureState(new RenderStateShard.TextureStateShard(texture, net.minecraft.util.TriState.FALSE, false))
            .setLightmapState(RenderStateShard.LIGHTMAP)
            .setOverlayState(RenderStateShard.OVERLAY)
            .createCompositeState(false));
    }

    private IafRenderType() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, path);
    }

    /** Pipelines the loader registers (NeoForge: RegisterRenderPipelinesEvent; Fabric precompiles them on use) */
    public static RenderPipeline[] pipelines() {
        return new RenderPipeline[]{GHOST_PIPELINE, STONE_CRACK_PIPELINE, DREAD_PORTAL_PIPELINE};
    }

    public static RenderType getGhost(ResourceLocation locationIn) {
        return GHOST.apply(locationIn);
    }

    /** The ghost by day: vanilla's translucent entity (the original: cutout no-cull shader, translucent, no cull) */
    public static RenderType getGhostDaytime(ResourceLocation locationIn) {
        return RenderType.entityTranslucent(locationIn);
    }

    public static RenderType getDreadlandsPortal() {
        return DREADLANDS_PORTAL;
    }

    /** A mob turned to stone: the stone texture with the cutout entity shader, culled (the original's state) */
    public static RenderType getStoneMobRenderType(float x, float y) {
        return RenderType.entityCutout(STONE_TEXTURE);
    }

    /** Ice of a frozen mob: the translucent beacon beam shader (as the original) */
    public static RenderType getIce(ResourceLocation locationIn) {
        return RenderType.beaconBeam(locationIn, true);
    }

    public static RenderType getStoneCrackRenderType(ResourceLocation crackTex) {
        return STONE_CRACK.apply(crackTex);
    }
}
