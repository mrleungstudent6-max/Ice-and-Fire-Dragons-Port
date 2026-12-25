package com.github.alexthe666.iceandfire.client.render.entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public class RenderStymphalianFeather extends ArrowRenderer<AbstractArrow, ArrowRenderState> {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("iceandfire:textures/models/stymphalianbird/feather.png");

    public RenderStymphalianFeather(EntityRendererProvider.Context context) {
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