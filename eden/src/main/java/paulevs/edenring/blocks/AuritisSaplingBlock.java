package paulevs.edenring.blocks;

import paulevs.edenring.lib.FeatureSaplingBlock;
import paulevs.edenring.registries.EdenFeatures;

public class AuritisSaplingBlock extends FeatureSaplingBlock {
	public AuritisSaplingBlock() {
		super((level, pos, state, rnd) -> EdenFeatures.placeInWorld(EdenFeatures.AURITIS_TREE, level, pos, rnd));
	}
}
