package paulevs.edenring.registries;

import paulevs.edenring.particles.LeafParticle;
import paulevs.edenring.particles.OscillatingParticle;
import paulevs.edenring.particles.WindParticle;
import paulevs.edenring.platform.EdenClientPlatform;

public class EdenParticleFactories {
	public static void register() {
		EdenClientPlatform.particle(EdenParticles.AURITIS_LEAF_PARTICLE, LeafParticle.ParticleFactory::new);
		EdenClientPlatform.particle(EdenParticles.WIND_PARTICLE, WindParticle.ParticleFactory::new);
		EdenClientPlatform.particle(EdenParticles.YOUNG_VOLVOX, OscillatingParticle.ParticleFactory::new);
	}
}
