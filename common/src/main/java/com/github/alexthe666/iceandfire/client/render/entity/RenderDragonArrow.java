package com.github.alexthe666.iceandfire.client.render.entity;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;

import com.github.alexthe666.iceandfire.entity.EntityDragonArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;


public class RenderDragonArrow extends ArrowRenderer<EntityDragonArrow, ArrowRenderState> {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("iceandfire:textures/models/misc/dragonbone_arrow.png");

    public RenderDragonArrow(EntityRendererProvider.Context context) {
        super(context);
    }


    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }

    @Override
    protected @NotNull ResourceLocation getTextureLocation(@NotNull ArrowRenderState state) {
        return TEXTURE;
    }
}