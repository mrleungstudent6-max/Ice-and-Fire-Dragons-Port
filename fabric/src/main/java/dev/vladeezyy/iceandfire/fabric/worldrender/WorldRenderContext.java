package dev.vladeezyy.iceandfire.fabric.worldrender;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.LevelRenderState;

/** What Fabric API's context of 1.21.10 gives, as far as it is used here */
public record WorldRenderContext(PoseStack matrices, LevelRenderState worldState, SubmitNodeCollector commandQueue) {
}
