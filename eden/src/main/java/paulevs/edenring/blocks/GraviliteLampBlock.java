package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.BaseBlock;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class GraviliteLampBlock extends BaseBlock {
	public GraviliteLampBlock() {
		super(P.copy(Blocks.LANTERN).requiresCorrectToolForDrops().lightLevel(state -> 15));
	}
}
