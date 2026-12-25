package dev.vladeezyy.iceandfire.fabric.worldrender.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.vladeezyy.iceandfire.fabric.worldrender.WorldRenderContext;
import dev.vladeezyy.iceandfire.fabric.worldrender.WorldRenderEvents;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Calls {@link WorldRenderEvents} */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow
    @Final
    private LevelRenderState levelRenderState;
    @Shadow
    @Final
    private SubmitNodeStorage submitNodeStorage;

    @Inject(method = "prepareCullFrustum", at = @At("RETURN"))
    private void iceandfire$frustum(CallbackInfoReturnable<Frustum> cir) {
        WorldRenderEvents.END_EXTRACTION.invoker().accept(cir.getReturnValue());
    }

    @Inject(method = "submitEntities", at = @At("HEAD"))
    private void iceandfire$beforeEntities(CallbackInfo ci) {
        WorldRenderEvents.BEFORE_ENTITIES.invoker().accept(new WorldRenderContext(new PoseStack(), this.levelRenderState, this.submitNodeStorage));
    }
}
