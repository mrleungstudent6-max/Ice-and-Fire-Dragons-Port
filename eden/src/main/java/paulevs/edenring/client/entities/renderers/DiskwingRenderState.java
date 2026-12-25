package paulevs.edenring.client.entities.renderers;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import paulevs.edenring.entities.DiskwingEntity.DiskwingType;

public class DiskwingRenderState extends LivingEntityRenderState {
	public DiskwingType variant = DiskwingType.VALUES[0];
	public float verticalSpeed;
}
