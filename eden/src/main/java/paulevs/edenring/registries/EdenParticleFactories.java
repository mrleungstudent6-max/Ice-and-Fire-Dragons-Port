package paulevs.edenring.registries;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import paulevs.edenring.particles.LeafParticle;
import paulevs.edenring.particles.OscillatingParticle;
import paulevs.edenring.particles.WindParticle;

public class EdenParticleFactories {
	public static void register(ParticleFactoryRegisterEvent event) {
		Minecraft.getInstance().particleEngine.register(EdenParticles.AURITIS_LEAF_PARTICLE, LeafParticle.ParticleFactory::new);
		Minecraft.getInstance().particleEngine.register(EdenParticles.WIND_PARTICLE, WindParticle.ParticleFactory::new);
		Minecraft.getInstance().particleEngine.register(EdenParticles.YOUNG_VOLVOX, OscillatingParticle.ParticleFactory::new);
	}
}
