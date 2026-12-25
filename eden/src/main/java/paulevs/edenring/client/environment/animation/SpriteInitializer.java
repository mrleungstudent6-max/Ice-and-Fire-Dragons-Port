package paulevs.edenring.client.environment.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

@FunctionalInterface
public interface SpriteInitializer {
	SpriteAnimation init(BlockPos origin, RandomSource random);
}
