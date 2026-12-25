package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Set;

/** Dragons with nothing but air around them skip the walk through every block of their big box, see {@link EntityDragonBase#onlyAirAround}. */
@Mixin(Entity.class)
public class EntityInsideBlocksMixin {
    @Inject(method = "checkInsideBlocks(Ljava/util/List;Ljava/util/Set;)V", at = @At("HEAD"), cancellable = true)
    private void iceandfire$onlyAir(List<?> movements, Set<?> inside, CallbackInfo ci) {
        if ((Object) this instanceof EntityDragonBase dragon && dragon.onlyAirAround()) {
            ci.cancel();
        }
    }
}
