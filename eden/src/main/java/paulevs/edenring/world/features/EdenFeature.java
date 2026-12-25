package paulevs.edenring.world.features;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Features have no configuration here: the codec of each one is the feature itself, {@link Context} is what older versions pass */
public abstract class EdenFeature implements Feature {
	private final MapCodec<EdenFeature> codec = MapCodec.unit(this);

	@Override
	public MapCodec<? extends Feature> codec() {
		return codec;
	}

	@Override
	public final boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		return place(new Context(level, chunkGenerator, random, origin));
	}

	public abstract boolean place(Context context);

	public static int getYOnSurface(WorldGenLevel level, int x, int z) {
		return level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
	}

	public static int getYOnSurfaceWG(WorldGenLevel level, int x, int z) {
		return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
	}

	public record Context(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {}
}
