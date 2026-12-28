package com.github.alexthe666.iceandfire.world.gen.mixin;

import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import paulevs.edenring.ModParts;

/** A world played with content = "both" remembers the dimension of the Eden Ring: with it switched off, Minecraft 1.18.2 did not open the world */
@Mixin(LevelStorageSource.class)
public abstract class LevelStorageSourceMixin {
    @ModifyArg(method = "readWorldGenSettings", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/Dynamic;)Lcom/mojang/serialization/DataResult;", remap = false))
    private static Dynamic<?> iceandfire$withoutEdenRing(Dynamic<?> settings) {
        return ModParts.EDEN_RING ? settings : settings.update("dimensions", dimensions -> dimensions.remove("edenring:edenring"));
    }
}
