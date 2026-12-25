package paulevs.edenring.world.features.plants;
import paulevs.edenring.world.features.EdenFeature;
import paulevs.edenring.lib.BlocksHelper;

import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import paulevs.edenring.world.features.basic.CeilScatterFeature;

public class RootsFeature extends CeilScatterFeature {
	@Override
	protected void generate(WorldGenLevel level, MutableBlockPos pos, RandomSource random) {
		BlocksHelper.setWithoutUpdate(level, pos, Blocks.HANGING_ROOTS);
	}
}
