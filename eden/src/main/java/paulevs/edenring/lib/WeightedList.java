package paulevs.edenring.lib;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/** From BCLib (MIT), without what is not used here */
public class WeightedList<T> {
	private final List<Float> weights = new ArrayList<>();
	private final List<T> values = new ArrayList<>();
	private float maxWeight;

	public WeightedList<T> add(T value, float weight) {
		maxWeight += weight;
		weights.add(maxWeight);
		values.add(value);
		return this;
	}

	public T get(RandomSource random) {
		if (maxWeight <= 0) return null;
		// summed weights are subtracted here as well: the terrain of the original depends on it
		float weight = random.nextFloat() * maxWeight;
		for (int i = 0; i < weights.size(); i++) {
			if (weight <= weights.get(i)) return values.get(i);
			weight -= weights.get(i);
		}
		return null;
	}
}
