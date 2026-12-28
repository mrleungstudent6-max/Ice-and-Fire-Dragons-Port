package paulevs.edenring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/** What a mod loader gives to those who draw in the level */
public record LevelSubmits(LevelRenderState levelState, SubmitNodeCollector collector, PoseStack poseStack) {}
