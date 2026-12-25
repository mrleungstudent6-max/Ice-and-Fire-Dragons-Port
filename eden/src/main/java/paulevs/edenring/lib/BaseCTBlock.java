package paulevs.edenring.lib;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import paulevs.edenring.blocks.EdenBlockProperties;

/** Connected textures: knows on which sides the same block is */
public class BaseCTBlock extends BaseBlock {
	public static final BooleanProperty[] DIRECTIONS = EdenBlockProperties.DIRECTIONS;

	public BaseCTBlock(Properties settings) {
		super(settings);
		BlockState state = getStateDefinition().any();
		for (BooleanProperty property : DIRECTIONS) {
			state = state.setValue(property, false);
		}
		registerDefaultState(state);
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
		stateManager.add(DIRECTIONS);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction facing, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		return getConnectedState(state, level, pos);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return getConnectedState(null, ctx.getLevel(), ctx.getClickedPos());
	}

	public BlockState getConnectedState(BlockState state, LevelReader level, BlockPos pos) {
		if (state == null) state = defaultBlockState();
		for (Direction dir : BlocksHelper.DIRECTIONS) {
			boolean value = canConnect(state, dir, level.getBlockState(pos.relative(dir)));
			state = state.setValue(DIRECTIONS[dir.get3DDataValue()], value);
		}
		return state;
	}

	protected boolean canConnect(BlockState center, Direction dir, BlockState side) {
		return side.is(this);
	}
}
