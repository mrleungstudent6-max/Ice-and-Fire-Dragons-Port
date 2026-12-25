package paulevs.edenring.blocks;
import paulevs.edenring.lib.BaseLeavesBlock;
import paulevs.edenring.lib.P;

import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MaterialColor;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenParticles;

public class AuritisLeavesBlock extends BaseLeavesBlock {
	
	public AuritisLeavesBlock() {
		super(P.copy(Blocks.AZALEA_LEAVES).color(MaterialColor.GOLD));
	}

	@Override
	public void animateTick(BlockState blockState, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(128) == 0 && level.getBlockState(pos.below()).isAir()) {
			float dx = random.nextFloat();
			float dz = random.nextFloat();
			level.addParticle(EdenParticles.AURITIS_LEAF_PARTICLE, pos.getX() + dx, pos.getY() - 0.01F, pos.getZ() + dz, 0, 0, 0);
		}
	}
}
