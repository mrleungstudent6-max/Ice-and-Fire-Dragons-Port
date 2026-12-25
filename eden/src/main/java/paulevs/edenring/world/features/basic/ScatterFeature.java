package paulevs.edenring.world.features.basic;
import paulevs.edenring.world.features.EdenFeature;
import paulevs.edenring.lib.BlocksHelper;
import paulevs.edenring.lib.MHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ScatterFeature extends EdenFeature {
	private Block block;
	
	public ScatterFeature(Block block) {
		this.block = block;
	}
	
	@Override
	@SuppressWarnings("deprecation")
	public boolean place(Context featurePlaceContext) {
		RandomSource random = featurePlaceContext.random();
		BlockPos center = featurePlaceContext.origin();
		WorldGenLevel level = featurePlaceContext.level();
		
		BlockState state = block.defaultBlockState();
		MutableBlockPos pos = new MutableBlockPos();
		int count = getCount(random);
		for (int i = 0; i < count; i++) {
			int px = center.getX() + Mth.floor(Math.clamp(random.nextGaussian() * 2 + 0.5F, -8, 8));
			int pz = center.getZ() + Mth.floor(Math.clamp(random.nextGaussian() * 2 + 0.5F, -8, 8));
			pos.setX(px);
			pos.setZ(pz);
			for (int y = 5; y > -5; y--) {
				pos.setY(center.getY() + y);
				if (level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP)) {
					pos.setY(pos.getY() + 1);
					if (level.getBlockState(pos).isAir() && state.canSurvive(level, pos)) {
						placeBlock(level, pos, state);
						break;
					}
				}
			}
		}
		
		return true;
	}
	
	protected int getCount(RandomSource random) {
		return MHelper.randRange(10, 20, random);
	}
	protected void placeBlock(WorldGenLevel level, BlockPos pos, BlockState state) {
		BlocksHelper.setWithoutUpdate(level, pos, state);
	}
}
