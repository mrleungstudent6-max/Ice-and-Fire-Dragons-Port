package com.github.alexthe666.iceandfire.forge.client.event;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Cancelable;
import com.github.alexthe666.iceandfire.forge.eventbus.api.Event;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;

public class RenderPlayerEvent extends Event {
    private final Player player;
    private final float partialTick;
    private final PoseStack poseStack;
    private final MultiBufferSource buffers;
    private final int packedLight;

    private RenderPlayerEvent(Player player, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        this.player = player;
        this.partialTick = partialTick;
        this.poseStack = poseStack;
        this.buffers = buffers;
        this.packedLight = packedLight;
    }

    public Player getEntity() {
        return this.player;
    }

    public float getPartialTick() {
        return this.partialTick;
    }

    public PoseStack getPoseStack() {
        return this.poseStack;
    }

    public MultiBufferSource getMultiBufferSource() {
        return this.buffers;
    }

    public int getPackedLight() {
        return this.packedLight;
    }

    @Cancelable
    public static class Pre extends RenderPlayerEvent {
        public Pre(Player player, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
            super(player, partialTick, poseStack, buffers, packedLight);
        }
    }
}
