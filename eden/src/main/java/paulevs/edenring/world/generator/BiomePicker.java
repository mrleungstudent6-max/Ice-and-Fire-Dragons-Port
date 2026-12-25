package paulevs.edenring.world.generator;

import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.List;

/** What of WorldWeaver's biome picker this mod uses: weighted biomes, each with weighted variants of itself (no edges) */
public class BiomePicker {
	private final List<Entry> biomes = new ArrayList<>();
	private float total;

	public Entry add(Holder<Biome> biome, float chance) {
		Entry entry = new Entry(biome, chance);
		biomes.add(entry);
		total += chance;
		return entry;
	}

	public Entry pick(RandomSource random) {
		return pick(biomes, total, random);
	}

	private static Entry pick(List<Entry> list, float total, RandomSource random) {
		double value = random.nextDouble() * total;
		for (Entry entry : list) {
			value -= entry.chance;
			if (value < 0) return entry;
		}
		return list.get(list.size() - 1);
	}

	public static class Entry {
		public final Holder<Biome> biome;
		private final float chance;
		private final List<Entry> variants = new ArrayList<>();
		private float total;

		private Entry(Holder<Biome> biome, float chance) {
			this.biome = biome;
			this.chance = chance;
			addVariant(this);
		}

		public void addVariant(Entry entry) {
			variants.add(entry);
			total += entry.chance;
		}

		public Entry pickVariant(RandomSource random) {
			return variants.size() == 1 ? this : pick(variants, total, random);
		}
	}
}
