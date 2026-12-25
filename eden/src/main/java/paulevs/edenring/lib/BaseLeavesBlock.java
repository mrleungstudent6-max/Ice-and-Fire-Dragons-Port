package paulevs.edenring.lib;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.LeavesBlock;

public class BaseLeavesBlock extends LeavesBlock {
	private static final MapCodec<BaseLeavesBlock> CODEC = simpleCodec(BaseLeavesBlock::new);

	public BaseLeavesBlock(Properties properties) {
		super(properties);
	}

	@Override
	public MapCodec<? extends LeavesBlock> codec() {
		return CODEC;
	}
}
