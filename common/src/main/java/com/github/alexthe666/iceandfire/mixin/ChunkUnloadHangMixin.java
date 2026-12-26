package com.github.alexthe666.iceandfire.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import java.util.Queue;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Minecraft 1.21 and 1.21.1 can hang for ever in "Saving worlds" when the server stops while chunks are still being
 * generated (a player who just flew fast): the unload task of such a chunk puts itself back into the queue, and the loop
 * that empties the queue never gets to the end, so the chunk never becomes ready. Mojang fixed it in 1.21.2. Here one
 * pass runs only the tasks that were in the queue when it began; the others wait for the next tick.
 */
@Mixin(ChunkMap.class)
public abstract class ChunkUnloadHangMixin {

    @WrapOperation(method = "processUnloads", at = @At(value = "INVOKE", target = "Ljava/util/Queue;poll()Ljava/lang/Object;"))
    private Object iceandfire$onePassOfUnloads(Queue<?> queue, Operation<Object> original, @Share("left") LocalIntRef left) {
        // counted from -size to -1, 0 is the start value of the shared local
        if (left.get() == 0) {
            left.set(-queue.size() - 1);
        }
        if (left.get() == -1) {
            return null;
        }
        left.set(left.get() + 1);
        return original.call(queue);
    }
}
