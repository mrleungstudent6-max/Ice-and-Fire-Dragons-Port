package paulevs.edenring.blocks;
import paulevs.edenring.lib.BaseRotatedPillarBlock;
import paulevs.edenring.lib.P;

import com.google.common.collect.Maps;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Optional;

public class GraviliteBlock extends BaseRotatedPillarBlock {
	public GraviliteBlock() {
		super(P.copy(Blocks.AMETHYST_BLOCK).lightLevel(state -> 15));
	}
	
	
}
