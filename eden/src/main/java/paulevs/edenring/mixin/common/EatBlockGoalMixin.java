package paulevs.edenring.mixin.common;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import paulevs.edenring.registries.EdenBlocks;

/** Sheep eat eden grass */
@Mixin(EatBlockGoal.class)
public class EatBlockGoalMixin {
	@Final
	@Shadow
	private Mob mob;

	@Final
	@Shadow
	private Level level;

	@Inject(method = "canUse()Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;blockPosition()Lnet/minecraft/core/BlockPos;"), cancellable = true)
	private void eden_canUse(CallbackInfoReturnable<Boolean> info) {
		if (level.getBlockState(mob.blockPosition().below()).is(EdenBlocks.EDEN_GRASS_BLOCK)) {
			info.setReturnValue(true);
		}
	}

	@Inject(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;below()Lnet/minecraft/core/BlockPos;"))
	private void eden_tick(CallbackInfo info) {
		BlockPos pos = mob.blockPosition().below();
		if (level.getBlockState(pos).is(EdenBlocks.EDEN_GRASS_BLOCK)) {
			if (level instanceof ServerLevel server && server.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
				level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(EdenBlocks.EDEN_GRASS_BLOCK.defaultBlockState()));
				level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
			mob.ate();
		}
	}
}
