package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.BaseBlock;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;


import java.util.Map;
import java.util.Optional;

public class VolvoxBlockDense extends BaseBlock {
	public VolvoxBlockDense() {
		super(P.wood().strength(1F).sound(BlockSoundSets.SLIME_BLOCK));
	}
	
	
}
