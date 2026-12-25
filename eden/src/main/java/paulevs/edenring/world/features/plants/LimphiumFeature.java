package paulevs.edenring.world.features.plants;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import paulevs.edenring.world.features.EdenFeature;
import paulevs.edenring.lib.MHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import paulevs.edenring.blocks.LimphiumSapling;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.world.features.basic.ScatterFeature;

public class LimphiumFeature extends ScatterFeature {
	public LimphiumFeature() {
		super(EdenBlocks.LIMPHIUM_SAPLING);
	}
	
	@Override
	public boolean place(Context fpc) {
		BlockPos origin = fpc.origin();
		WorldGenLevel level = fpc.level();
		origin = level.getHeightmapPos(Types.WORLD_SURFACE, origin);
		return super.place(new Context(level, fpc.chunkGenerator(), fpc.random(), origin));
	}
	
	@Override
	protected int getCount(RandomSource random) {
		return MHelper.randRange(5, 10, random);
	}
	
	@Override
	protected void placeBlock(WorldGenLevel level, BlockPos pos, BlockState state) {
		LimphiumSapling.grow(level, level.getRandom(), pos, state);
	}
}
