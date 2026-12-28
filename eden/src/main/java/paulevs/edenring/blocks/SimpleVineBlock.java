package paulevs.edenring.blocks;
import paulevs.edenring.lib.BaseVineBlock;

import com.google.common.collect.Maps;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Optional;

public class SimpleVineBlock extends BaseVineBlock {
	private final boolean tripple;
	
	public SimpleVineBlock() {
		this(false);
	}
	
	public SimpleVineBlock(boolean tripple) {
		this.tripple = tripple;
	}


}
