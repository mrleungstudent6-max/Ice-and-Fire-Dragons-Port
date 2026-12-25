package paulevs.edenring.world.generator;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import paulevs.edenring.lib.MHelper;
import paulevs.edenring.noise.InterpolationCell;

/**
 * The islands and caves as a density function. The original filled the chunk from a mixin in the noise generator; here
 * the noise settings of the dimension simply name this function.
 */
public final class EdenTerrain implements DensityFunction.SimpleFunction {
	public static final EdenTerrain INSTANCE = new EdenTerrain();
	public static final MapCodec<EdenTerrain> CODEC = MapCodec.unit(INSTANCE);
	private static final KeyDispatchDataCodec<EdenTerrain> KEY_CODEC = KeyDispatchDataCodec.of(CODEC);
	private static final int MIN_Y = 0;
	private static final int HEIGHT = 320;
	/** Single columns are asked for one by one (structures, spawn heights): the last chunks of each thread */
	private static final ThreadLocal<Cache> CACHE = ThreadLocal.withInitial(Cache::new);

	private EdenTerrain() {}

	static int index(int x, int y, int z, int height) {
		return ((x << 4) | z) * height + y;
	}

	private static float[] compute(ChunkPos chunkPos) {
		final BlockPos origin = new BlockPos(chunkPos.getMinBlockX(), MIN_Y, chunkPos.getMinBlockZ());
		final int maxCell = HEIGHT / 8 + 1;
		TerrainGenerator generator = MultiThreadGenerator.getTerrainGenerator();
		InterpolationCell cellTerrain = new InterpolationCell(generator, 3, maxCell, 8, 8, origin);
		InterpolationCell cellTerrain2 = new InterpolationCell(generator, 4, maxCell + 1, 8, 8, origin.offset(-4, -4, -4));

		int minY = MHelper.max(MIN_Y, MHelper.min(cellTerrain.getMinY(), cellTerrain2.getMinY()));
		int maxY = MHelper.min(MIN_Y + HEIGHT, MHelper.max(cellTerrain.getMaxY(), cellTerrain2.getMaxY()));

		float[] density = new float[256 * HEIGHT];
		java.util.Arrays.fill(density, -1);
		if (minY >= maxY) return density;
		MutableBlockPos pos = new MutableBlockPos();
		MutableBlockPos wpos = new MutableBlockPos();
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				int column = index(x, 0, z, HEIGHT) - MIN_Y;
				for (int y = minY; y < maxY; y++) {
					float d1 = cellTerrain.get(pos.set(x, y, z), true);
					float d2 = cellTerrain2.get(wpos.set(x + origin.getX(), y, z + origin.getZ()), false);
					density[column + y] = (d1 + d2) * 0.5F;
				}
			}
		}
		CaveGenerator.carve(chunkPos, MIN_Y, HEIGHT, density, cellTerrain);
		return density;
	}

	@Override
	public double compute(FunctionContext context) {
		int blockX = context.blockX();
		int blockY = context.blockY();
		int blockZ = context.blockZ();
		if (blockY < MIN_Y || blockY >= MIN_Y + HEIGHT) return -1;
		return CACHE.get().get(blockX >> 4, blockZ >> 4)[index(blockX & 15, blockY - MIN_Y, blockZ & 15, HEIGHT)];
	}

	@Override
	public double minValue() {
		return -16;
	}

	@Override
	public double maxValue() {
		return 16;
	}

	@Override
	public KeyDispatchDataCodec<? extends DensityFunction> codec() {
		return KEY_CODEC;
	}

	private static final class Cache {
		private static final int SIZE = 4;
		private final long[] keys = new long[SIZE];
		private final float[][] values = new float[SIZE][];
		private int version = -1;
		private int last;
		private int next;

		private float[] get(int cx, int cz) {
			long key = ChunkPos.asLong(cx, cz);
			if (version != MultiThreadGenerator.version()) {
				java.util.Arrays.fill(values, null);
				version = MultiThreadGenerator.version();
			}
			if (values[last] != null && keys[last] == key) return values[last];
			for (int i = 0; i < SIZE; i++) {
				if (values[i] != null && keys[i] == key) {
					last = i;
					return values[i];
				}
			}
			next = (next + 1) % SIZE;
			keys[next] = key;
			values[next] = compute(new ChunkPos(cx, cz));
			last = next;
			return values[next];
		}
	}
}
