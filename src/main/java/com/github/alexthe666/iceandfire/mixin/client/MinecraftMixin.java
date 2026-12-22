package com.github.alexthe666.iceandfire.mixin.client;

import com.github.alexthe666.iceandfire.forge.client.event.ScreenEvent;
import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.player.PlayerInteractEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** ScreenEvent.Opening and PlayerInteractEvent.LeftClickEmpty */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Nullable
    public ClientLevel level;

    @Shadow
    @Nullable
    public LocalPlayer player;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    @Nullable
    private Screen iceandfire$openScreen(@Nullable Screen screen) {
        Screen opening = screen == null && this.level == null ? new TitleScreen() : screen;
        if (opening == null) {
            return null;
        }
        ScreenEvent.Opening event = new ScreenEvent.Opening(opening);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getNewScreen();
    }

    @Inject(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V", shift = At.Shift.AFTER))
    private void iceandfire$leftClickEmpty(CallbackInfoReturnable<Boolean> cir) {
        MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickEmpty(this.player));
    }
}
