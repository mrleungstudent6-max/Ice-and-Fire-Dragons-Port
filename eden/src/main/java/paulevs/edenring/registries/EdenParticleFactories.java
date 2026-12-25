package paulevs.edenring.registries;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import paulevs.edenring.particles.LeafParticle;
import paulevs.edenring.particles.OscillatingParticle;
import paulevs.edenring.particles.WindParticle;

public class EdenParticleFactories {
	public static void register() {
		ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
		registry.register(EdenParticles.AURITIS_LEAF_PARTICLE, LeafParticle.ParticleFactory::new);
		registry.register(EdenParticles.WIND_PARTICLE, WindParticle.ParticleFactory::new);
		registry.register(EdenParticles.YOUNG_VOLVOX, OscillatingParticle.ParticleFactory::new);
	}
}
