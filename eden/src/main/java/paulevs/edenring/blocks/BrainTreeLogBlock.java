package paulevs.edenring.blocks;
import paulevs.edenring.lib.BaseRotatedPillarBlock;
import paulevs.edenring.lib.P;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BrainTreeLogBlock extends BaseRotatedPillarBlock {
	public BrainTreeLogBlock() {
		super(P.copy(Blocks.IRON_BLOCK).sound(BlockSoundSets.NETHERITE_BLOCK));
	}
}
