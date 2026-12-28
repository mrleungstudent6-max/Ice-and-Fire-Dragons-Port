package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.BaseBlock;

import com.google.common.collect.Lists;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;


import java.util.Map;
import java.util.Optional;

public class VolvoxBlockDense extends BaseBlock {
	public VolvoxBlockDense() {
		super(P.wood().strength(1F).sound(SoundType.SLIME_BLOCK));
	}
	
	
}
