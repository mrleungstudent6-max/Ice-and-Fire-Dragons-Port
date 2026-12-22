package com.github.alexthe666.iceandfire.forge.client.event;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Event;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public class RenderLevelStageEvent extends Event {
    public enum Stage {
        AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS, AFTER_TRIPWIRE_BLOCKS
    }

    private final Stage stage;
    private final PoseStack poseStack;
    private final float partialTick;
    private final Camera camera;

    public RenderLevelStageEvent(Stage stage, PoseStack poseStack, float partialTick, Camera camera) {
        this.stage = stage;
        this.poseStack = poseStack;
        this.partialTick = partialTick;
        this.camera = camera;
    }

    public Stage getStage() {
        return this.stage;
    }

    public PoseStack getPoseStack() {
        return this.poseStack;
    }

    public float getPartialTick() {
        return this.partialTick;
    }

    public Camera getCamera() {
        return this.camera;
    }
}
