package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.recipe.IafBannerPatternNames;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.Locale;

/** Forge's extension of the enum: the patterns of the mod, before the class counts its constants */
@Mixin(BannerPattern.class)
public abstract class BannerPatternMixin {
    @Shadow
    @Final
    @Mutable
    private static BannerPattern[] $VALUES;

    @Invoker("<init>")
    private static BannerPattern iaf_create(String enumName, int ordinal, String filename, String hashname, boolean hasPatternItem) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BannerPattern;values()[Lnet/minecraft/world/level/block/entity/BannerPattern;", ordinal = 0))
    private static void iaf_addPatterns(CallbackInfo ci) {
        String[] names = IafBannerPatternNames.NAMES;
        int first = $VALUES.length;
        BannerPattern[] patterns = Arrays.copyOf($VALUES, first + names.length);
        for (int i = 0; i < names.length; i++) {
            String file = "iceandfire_" + names[i];
            patterns[first + i] = iaf_create(file.toUpperCase(Locale.ROOT), first + i, file, "iceandfire." + file, true);
        }
        $VALUES = patterns;
    }
}
