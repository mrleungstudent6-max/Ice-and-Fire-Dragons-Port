package paulevs.edenring.lib;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;

public class BaseLeavesBlock extends LeavesBlock {
	private static final MapCodec<BaseLeavesBlock> CODEC = simpleCodec(BaseLeavesBlock::new);

	public BaseLeavesBlock(Properties properties) {
		super(0.0F, properties);
	}

	@Override
	public MapCodec<? extends LeavesBlock> codec() {
		return CODEC;
	}

	@Override
	protected void spawnFallingLeavesParticle(Level level, BlockPos pos, RandomSource random) {}
}
