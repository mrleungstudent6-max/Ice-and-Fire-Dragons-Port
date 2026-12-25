package com.github.alexthe666.iceandfire.client.render.entity;

import com.github.alexthe666.iceandfire.entity.EntityDreadHorse;
import net.minecraft.client.model.AbstractEquineModel;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** The dread knight's horse: vanilla's horse model with the dread texture and glowing eyes (26.x horse renderer) */
public class RenderDreadHorse extends AbstractHorseRenderer<EntityDreadHorse, EquineRenderState, AbstractEquineModel<EquineRenderState>> {
    public static final ResourceLocation TEXTURE = ResourceLocation.parse("iceandfire:textures/models/dread/dread_knight_horse.png");
    public static final ResourceLocation TEXTURE_EYES = ResourceLocation.parse("iceandfire:textures/models/dread/dread_knight_horse_eyes.png");
    private static final RenderType EYES = RenderType.eyes(TEXTURE_EYES);

    public RenderDreadHorse(EntityRendererProvider.Context context) {
        // the skeleton horse's layer: the same model without the 1.1 scale vanilla's horse layer has since 1.21.4 (1.21.1 drew it unscaled)
        super(context, new HorseModel(context.bakeLayer(ModelLayers.SKELETON_HORSE)), new HorseModel(context.bakeLayer(ModelLayers.HORSE_BABY)));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(EquineRenderState state) {
        return TEXTURE;
    }

    @Override
    public EquineRenderState createRenderState() {
        return new EquineRenderState();
    }
}
