package com.github.alexthe666.iceandfire.world.gen.mixin;

import com.github.alexthe666.iceandfire.entity.util.ISkipsTarget;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A piercing arrow whose hit was canceled looked for its next target and found the same one for ever: the game hung */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin implements ISkipsTarget {
    @Unique
    private boolean iceandfire$endSearch;

    @Override
    public void iceandfire$endSearch() {
        this.iceandfire$endSearch = true;
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;getPierceLevel()B"))
    private byte iceandfire$pierceLevel(AbstractArrow arrow) {
        if (this.iceandfire$endSearch) {
            this.iceandfire$endSearch = false;
            return 0;
        }
        return arrow.getPierceLevel();
    }
}
