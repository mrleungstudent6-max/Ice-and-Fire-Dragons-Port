package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.BaseBlock;
import net.minecraft.world.level.redstone.Orientation;

import com.google.common.collect.Maps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.Map;
import java.util.Optional;

public class GravityCompressorBlock extends BaseBlock {
	public static final IntegerProperty POWER = BlockStateProperties.POWER;
	
	public GravityCompressorBlock() {
		super(P.copy(Blocks.STONE).strength(1.5F).lightLevel(state -> state.getValue(POWER)));
		registerDefaultState(getStateDefinition().any().setValue(POWER, 0));
	}
	
	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
		stateManager.add(POWER);
	}
	
	
	
	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation, boolean bl) {
		BlockState newState = updateSignal(state, level, pos);
		if (!newState.equals(state)) {
			level.setBlockAndUpdate(pos, newState);
		}
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockPos pos = ctx.getClickedPos();
		Level level = ctx.getLevel();
		return updateSignal(defaultBlockState(), level, pos);
	}
	
	private BlockState updateSignal(BlockState state, Level level, BlockPos pos) {
		int signal = level.getBestNeighborSignal(pos);
		return state.setValue(POWER, signal);
	}
}
