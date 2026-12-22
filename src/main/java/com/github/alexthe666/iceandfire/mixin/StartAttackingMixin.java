package com.github.alexthe666.iceandfire.mixin;

import com.github.alexthe666.iceandfire.forge.common.MinecraftForge;
import com.github.alexthe666.iceandfire.forge.event.entity.living.LivingChangeTargetEvent;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** LivingChangeTargetEvent of the mobs whose target is in their brain */
@Mixin(StartAttacking.class)
public abstract class StartAttackingMixin {
    @ModifyVariable(method = "create(Ljava/util/function/Predicate;Ljava/util/function/Function;)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;", at = @At("HEAD"), argsOnly = true)
    private static <E extends Mob> Function<E, Optional<? extends LivingEntity>> iceandfire$changeTarget(Function<E, Optional<? extends LivingEntity>> finder) {
        return mob -> {
            Optional<? extends LivingEntity> target = finder.apply(mob);
            if (target.isPresent() && mob.canAttack(target.get())) {
                LivingChangeTargetEvent event = new LivingChangeTargetEvent(mob, target.get());
                return MinecraftForge.EVENT_BUS.post(event) ? Optional.empty() : Optional.ofNullable(event.getNewTarget());
            }
            return target;
        };
    }
}
