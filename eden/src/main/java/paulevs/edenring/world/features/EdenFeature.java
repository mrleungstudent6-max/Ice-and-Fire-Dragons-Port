package paulevs.edenring.world.features;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Features have no configuration here: {@link Context} is what {@link FeaturePlaceContext} has besides it */
public abstract class EdenFeature extends Feature<NoneFeatureConfiguration> {
	protected EdenFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public final boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return place(new Context(context.level(), context.chunkGenerator(), context.random(), context.origin()));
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
