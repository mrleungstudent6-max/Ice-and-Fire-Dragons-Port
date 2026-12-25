package paulevs.edenring.world.features.basic;
import paulevs.edenring.world.features.EdenFeature;
import paulevs.edenring.lib.BlocksHelper;
import paulevs.edenring.lib.MHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import paulevs.edenring.blocks.SixSidePlant;

public class SixSideScatter extends EdenFeature {
	private SixSidePlant block;
	
	public SixSideScatter(SixSidePlant block) {
		this.block = block;
	}
	
	@Override
	public boolean place(Context featurePlaceContext) {
		RandomSource random = featurePlaceContext.random();
		BlockPos center = featurePlaceContext.origin();
		WorldGenLevel level = featurePlaceContext.level();
		
		int minX = center.getX() & 0xFFFFFFF0;
		int minZ = center.getZ() & 0xFFFFFFF0;
		
		int px = minX | random.nextInt(16);
		int py = MHelper.randRange(32, 224, random);
		int pz = minZ | random.nextInt(16);
		
		MutableBlockPos pos = new MutableBlockPos();
		for (int x = -4; x < 5; x++) {
			pos.setX(px + x);
			for (int z = -4; z < 5; z++) {
				pos.setZ(pz + z);
				for (int y = -4; y < 5; y++) {
					pos.setY(py + y);
					if (random.nextInt(3) == 0 && Math.abs(x) + Math.abs(y) + Math.abs(z) < 7) {
						if (level.getBlockState(pos).isAir()) {
							BlockState state = block.getAttachedState(level, pos);
							if (state != null) {
								BlocksHelper.setWithoutUpdate(level, pos, state);
							}
						}
					}
				}
			}
		}
		
		return true;
	}
}
