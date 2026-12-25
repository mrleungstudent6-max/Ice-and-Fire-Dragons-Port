package paulevs.edenring.lib;

import net.minecraft.world.level.block.LeavesBlock;

import java.util.Optional;

public class BaseLeavesBlock extends LeavesBlock {
	public BaseLeavesBlock(Properties properties) {
		super(Optional.empty(), properties);
	}
}
