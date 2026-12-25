package paulevs.edenring.world.generator;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import paulevs.edenring.noise.InterpolationCell;
import paulevs.edenring.registries.EdenBiomes;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public class EdenBiomeSource extends BiomeSource {
	public static final MapCodec<EdenBiomeSource> CODEC = RecordCodecBuilder.mapCodec(
		(instance) -> instance.group(
			RegistryOps.retrieveGetter(Registries.BIOME)
		).apply(instance, instance.stable(EdenBiomeSource::new))
	);

	private static final List<ResourceKey<Biome>> LAND = List.of(
		EdenBiomes.BRAINSTORM, EdenBiomes.GOLDEN_FOREST, EdenBiomes.LAKESIDE_DESERT, EdenBiomes.MYCOTIC_FOREST,
		EdenBiomes.OLD_MYCOTIC_FOREST, EdenBiomes.PULSE_FOREST, EdenBiomes.STONE_GARDEN, EdenBiomes.WIND_VALLEY
	);
	private static final List<ResourceKey<Biome>> VOID = List.of(EdenBiomes.AIR_OCEAN, EdenBiomes.GRAVILITE_DEBRIS_FIELD, EdenBiomes.SKY_COLONY);
	private static final List<ResourceKey<Biome>> CAVE = List.of(EdenBiomes.EMPTY_CAVE, EdenBiomes.ERODED_CAVE);

	private final Map<Long, InterpolationCell> terrainCache = new ConcurrentHashMap<>();
	private final HolderGetter<Biome> getter;
	private volatile HexBiomeMap mapLand;
	private volatile HexBiomeMap mapVoid;
	private volatile HexBiomeMap mapCave;

	public EdenBiomeSource(HolderGetter<Biome> getter) {
		this.getter = getter;
	}

	private synchronized void initMaps(long seed) {
		BiomePicker land = new BiomePicker();
		BiomePicker.Entry mycoticForest = null;
		for (ResourceKey<Biome> key : LAND) {
			BiomePicker.Entry entry = land.add(getter.getOrThrow(key), key == EdenBiomes.OLD_MYCOTIC_FOREST ? 0.5F : 1.0F);
			if (key == EdenBiomes.MYCOTIC_FOREST) mycoticForest = entry;
			// the old forest is a biome of its own and grows inside of the common one
			if (key == EdenBiomes.OLD_MYCOTIC_FOREST) mycoticForest.addVariant(entry);
		}
		BiomePicker empty = new BiomePicker();
		VOID.forEach(key -> empty.add(getter.getOrThrow(key), 1.0F));
		BiomePicker cave = new BiomePicker();
		CAVE.forEach(key -> cave.add(getter.getOrThrow(key), 1.0F));

		mapVoid = new HexBiomeMap(seed, GeneratorOptions.biomeSizeVoid, empty);
		mapCave = new HexBiomeMap(seed, GeneratorOptions.biomeSizeCave, cave);
		mapLand = new HexBiomeMap(seed, GeneratorOptions.biomeSizeLand, land);
	}

	@Override
	protected MapCodec<? extends BiomeSource> codec() {
		return CODEC;
	}

	@Override
	public NoiseBiomeResolver createResolver(Climate.Sampler sampler) {
		return this::getNoiseBiome;
	}

	private Holder<Biome> getNoiseBiome(int x, int y, int z) {
		if (mapLand == null) initMaps(0);
		cleanCache(x, z);

		int px = (x << 2) | 2;
		int py = (y << 2) | 2;
		int pz = (z << 2) | 2;

		InterpolationCell cell = terrainCache.computeIfAbsent(ChunkPos.pack(px >> 4, pz >> 4), key ->
			new InterpolationCell(MultiThreadGenerator.getTerrainGenerator(), 3, 33, 8, 8, new BlockPos((px >> 4) << 4, 0, (pz >> 4) << 4)));
		MutableBlockPos pos = new MutableBlockPos(px, 0, pz);

		if (isLand(cell, pos)) {
			return isCave(cell, pos.setY(py)) ? mapCave.getBiome(px, pz) : mapLand.getBiome(px, pz);
		}
		return mapVoid.getBiome(px, pz);
	}

	public void setSeed(long seed) {
		terrainCache.clear();
		initMaps(seed);
	}

	private void cleanCache(int x, int z) {
		if ((x & 63) == 0 && (z & 63) == 0) {
			terrainCache.clear();
			mapLand.clearCache();
			mapVoid.clearCache();
			mapCave.clearCache();
		}
	}

	private boolean isLand(InterpolationCell cell, MutableBlockPos pos) {
		for (short py = 0; py < 256; py += 8) {
			if (cell.get(pos.setY(py), false) > -0.05F) {
				return true;
			}
		}
		return false;
	}

	private boolean isCave(InterpolationCell cell, MutableBlockPos pos) {
		if (pos.getY() < 8 || pos.getY() > 240) return false;
		boolean v1 = cell.get(pos, false) > 0.0F;
		boolean v2 = cell.get(pos.setY(pos.getY() + 12), false) > 0.0F;
		boolean v3 = cell.get(pos.setY(pos.getY() - 16), false) > 0.0F;
		return v1 && v2 && v3;
	}

	@Override
	protected Stream<Holder<Biome>> collectPossibleBiomes() {
		return Stream.of(LAND, VOID, CAVE).flatMap(List::stream).map(getter::getOrThrow);
	}
}
