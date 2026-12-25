package com.github.alexthe666.iceandfire.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** A stack with its model looked up, to be drawn later: what the mod uses of 1.21.4's ItemStackRenderState */
public final class IafItemState {
    private ItemStack stack = ItemStack.EMPTY;
    private ItemDisplayContext display = ItemDisplayContext.NONE;
    private BakedModel model;

    public void update(ItemStack stack, ItemDisplayContext display, @Nullable Level level, @Nullable LivingEntity holder, int seed) {
        this.stack = stack;
        this.display = display;
        this.model = renderer().getModel(stack, level, holder, seed);
    }

    /** Whether the item is drawn as a 3D (block-lit) model */
    public boolean usesBlockLight() {
        return this.model.usesBlockLight();
    }

    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        renderer().render(this.stack, this.display, false, poseStack, buffers, light, overlay, this.model);
    }

    private static ItemRenderer renderer() {
        return Minecraft.getInstance().getItemRenderer();
    }
}
