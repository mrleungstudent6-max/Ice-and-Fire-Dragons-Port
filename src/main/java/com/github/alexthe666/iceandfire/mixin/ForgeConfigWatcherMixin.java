package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.IceAndFire;
import com.github.alexthe666.iceandfire.fabric.ConfigStart;
import net.minecraftforge.fml.config.ModConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * When options are missing in a config, Forge Config API Port writes the file again at the start, and its own file watcher may
 * read it half written: every option, "content" too, went back to its default. The watcher waits until the game has started.
 */
@Mixin(targets = "net.minecraftforge.fml.config.ConfigFileTypeHandler$ConfigWatcher", remap = false)
public class ForgeConfigWatcherMixin {
    @Shadow
    @Final
    private ModConfig modConfig;

    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void iceandfire_notWhileStarting(CallbackInfo info) {
        if (!ConfigStart.done && modConfig.getModId().equals(IceAndFire.MODID)) info.cancel();
    }
}
