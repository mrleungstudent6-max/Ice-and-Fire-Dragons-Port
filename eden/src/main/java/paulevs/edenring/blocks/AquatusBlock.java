package paulevs.edenring.blocks;
import paulevs.edenring.lib.BaseRotatedPillarBlock;
import paulevs.edenring.lib.P;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class AquatusBlock extends BaseRotatedPillarBlock {
	public AquatusBlock() {
		super(P.copy(Blocks.OAK_PLANKS).sound(BlockSoundSets.WART_BLOCK));
	}
}
