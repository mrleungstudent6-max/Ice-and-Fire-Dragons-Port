package paulevs.edenring.world.features.basic;
import paulevs.edenring.world.features.EdenFeature;
import paulevs.edenring.lib.BaseDoublePlantBlock;
import paulevs.edenring.lib.BlocksHelper;
import paulevs.edenring.lib.MHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class DoubleScatterFeature extends ScatterFeature {
	private int count;
	
	public DoubleScatterFeature(Block block, int count) {
		super(block);
		this.count = count;
	}
	
	public DoubleScatterFeature(Block block) {
		this(block, 20);
	}
	
	@Override
	protected int getCount(RandomSource random) {
		return MHelper.randRange(count >> 1, count, random);
	}
	
	@Override
	protected void placeBlock(WorldGenLevel level, BlockPos pos, BlockState state) {
		BlockPos above = pos.above();
		if (level.getBlockState(above).isAir()) {
			BlocksHelper.setWithoutUpdate(level, pos, state);
			BlocksHelper.setWithoutUpdate(level, above, state.setValue(BaseDoublePlantBlock.TOP, true));
		}
	}
}
