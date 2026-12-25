package com.github.alexthe666.iceandfire.client.render;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.client.render.tile.RenderDreadPortal;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.ShaderProgram;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;

import java.util.function.Function;

/**
 * The mod's render types: the ghost's blending, the
 * stone crack overlay and the Dreadlands portal shader; the rest are vanilla types with the same shader and states.
 */
public final class IafRenderType extends RenderType {

    private static final ResourceLocation STONE_TEXTURE = ResourceLocation.parse("textures/block/stone.png");

    /** The ghost: premultiplied blending (ONE, ONE_MINUS_SRC_ALPHA) */
    private static final TransparencyStateShard GHOST_TRANSPARENCY = new TransparencyStateShard("translucent_ghost_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    /** The Dreadlands portal: assets/iceandfire/shaders/core/rendertype_dread_portal.* (5 layers as the original) */
    private static final RenderType DREADLANDS_PORTAL = create("dreadlands_portal", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
        CompositeState.builder()
            .setShaderState(new ShaderStateShard(new ShaderProgram(id("core/rendertype_dread_portal"), DefaultVertexFormat.POSITION_COLOR, ShaderDefines.EMPTY)))
            .setTextureState(MultiTextureStateShard.builder()
                .add(RenderDreadPortal.DREAD_PORTAL_BACKGROUND, false, false)
                .add(RenderDreadPortal.DREAD_PORTAL, false, false)
                .build()).createCompositeState(false));

    private static final Function<ResourceLocation, RenderType> GHOST = Util.memoize(texture -> entity("ghost_iaf", GHOST_TRANSPARENCY, LEQUAL_DEPTH_TEST, COLOR_DEPTH_WRITE, texture));
    /** The crack overlay of a stone statue: translucent, only where the statue already is (equal depth) */
    private static final Function<ResourceLocation, RenderType> STONE_CRACK = Util.memoize(texture -> entity("stone_entity_type_crack", TRANSLUCENT_TRANSPARENCY, EQUAL_DEPTH_TEST, COLOR_WRITE, texture));

    /** Vanilla's entity shader (cutout, no cull) with other blending */
    private static RenderType entity(String name, TransparencyStateShard blend, DepthTestStateShard depth, WriteMaskStateShard write, ResourceLocation texture) {
        return create(name, DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true, CompositeState.builder()
            .setShaderState(RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
            .setTextureState(new TextureStateShard(texture, net.minecraft.util.TriState.FALSE, false))
            .setTransparencyState(blend)
            .setDepthTestState(depth)
            .setWriteMaskState(write)
            .setCullState(NO_CULL)
            .setLightmapState(LIGHTMAP)
            .setOverlayState(OVERLAY)
            .createCompositeState(false));
    }

    private IafRenderType() {
        super("iceandfire", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false, () -> {}, () -> {});
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(IceAndFire.MODID, path);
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
