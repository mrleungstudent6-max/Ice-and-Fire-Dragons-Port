package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MaterialColor;

import paulevs.edenring.lib.BaseCTBlock;


public class BalloonMushroomBlock extends BaseCTBlock {
	public static final BooleanProperty NATURAL = EdenBlockProperties.NATURAL;
	
	public BalloonMushroomBlock() {
		super(P.copy(Blocks.MUSHROOM_STEM).color(MaterialColor.COLOR_PURPLE));
		registerDefaultState(defaultBlockState().setValue(NATURAL, false));
	}
	
	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
		super.createBlockStateDefinition(stateManager);
		stateManager.add(NATURAL);
	}
}
