package paulevs.edenring.registries;

import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import paulevs.edenring.particles.LeafParticle;
import paulevs.edenring.particles.OscillatingParticle;
import paulevs.edenring.particles.WindParticle;

public class EdenParticleFactories {
	public static void register(RegisterParticleProvidersEvent event) {
		event.register(EdenParticles.AURITIS_LEAF_PARTICLE, LeafParticle.ParticleFactory::new);
		event.register(EdenParticles.WIND_PARTICLE, WindParticle.ParticleFactory::new);
		event.register(EdenParticles.YOUNG_VOLVOX, OscillatingParticle.ParticleFactory::new);
	}
}
