package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.BaseBlockNotFull;
import paulevs.edenring.lib.BlocksHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;

import com.google.common.collect.Maps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import paulevs.edenring.blocks.EdenBlockProperties.BalloonMushroomStemState;

import java.util.Map;
import java.util.Optional;

public class BranchBlock extends BaseBlockNotFull {
	public static final BooleanProperty[] DIRECTIONS = EdenBlockProperties.DIRECTIONS;
	private static final VoxelShape CENTER = box(4, 4, 4, 12, 12, 12);
	private static final VoxelShape[] DIRECTION_SHAPES = new VoxelShape[] {
		box(4, 0, 4, 12, 4, 12), // DOWN
		box(4, 12, 4, 12, 16, 12), // UP
		box(4, 4, 0, 12, 12, 4), // NORTH
		box(4, 4, 12, 12, 12, 16), // SOUTH
		box(0, 4, 4, 4, 12, 12), // WEST
		box(12, 4, 4, 16, 12, 12) // EAST
	};
	private final Map<BlockState, VoxelShape> shapesCache = Maps.newHashMap();
	
	public BranchBlock(Block block) {
		this(P.copy(block));
	}
	
	public BranchBlock(Properties properties) {
		super(properties);
		BlockState state = getStateDefinition().any();
		for (BooleanProperty property: DIRECTIONS) {
			state = state.setValue(property, false);
		}
		registerDefaultState(state);
	}
	
	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
		stateManager.add(DIRECTIONS);
	}
	
	@Override
	public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
		return shapesCache.computeIfAbsent(blockState, i -> {
			VoxelShape voxelShape = CENTER;
			for (int index = 0; index < DIRECTIONS.length; index++) {
				if (blockState.getValue(DIRECTIONS[index])) {
					voxelShape = Shapes.or(voxelShape, DIRECTION_SHAPES[index]);
				}
			}
			return voxelShape;
		});
	}
	
	@Override
	public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction facing, BlockPos neighborPos, BlockState neighborState, RandomSource shapeRandom) {
		return getConnectedState(level, pos);
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockPos pos = ctx.getClickedPos();
		Level level = ctx.getLevel();
		return getConnectedState(level, pos);
	}
	
	public BlockState getConnectedState(LevelReader level, BlockPos pos) {
		BlockState state = defaultBlockState();
		for (Direction dir: BlocksHelper.DIRECTIONS) {
			if (isWall(level, pos.relative(dir), dir)) {
				int index = dir.get3DDataValue();
				state = state.setValue(DIRECTIONS[index], true);
			}
		}
		return state;
	}
	
	private boolean isWall(LevelReader level, BlockPos pos, Direction face) {
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof BalloonMushroomStemBlock) {
			BalloonMushroomStemState stem = state.getValue(BalloonMushroomStemBlock.BALLOON_MUSHROOM_STEM);
			if (stem == BalloonMushroomStemState.UP && face.getAxis() == Axis.Y) return true;
			if (stem == BalloonMushroomStemState.EAST_WEST && face.getAxis() == Axis.X) return true;
			if (stem == BalloonMushroomStemState.NORTH_SOUTH && face.getAxis() == Axis.Z) return true;
		}
		return state.is(this) || state.isFaceSturdy(level, pos, face.getOpposite());
	}
	
	
}
