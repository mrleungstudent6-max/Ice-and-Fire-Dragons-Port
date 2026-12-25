package paulevs.edenring.lib;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** BCLib AbstractVineBlock and BaseVineBlock: bonemeal makes the vine longer, up to 32 blocks */
public class BaseVineBlock extends BaseBlockNotFull implements BonemealableBlock {
	public static final EnumProperty<TripleShape> SHAPE = TripleShape.PROPERTY;
	private static final VoxelShape VOXEL_SHAPE = box(2, 0, 2, 14, 16, 14);
	private static final int MAX_LENGTH = 32;

	public BaseVineBlock() {
		this(0, false);
	}

	public BaseVineBlock(int light) {
		this(light, false);
	}

	public BaseVineBlock(int light, boolean onlyBottomIsLit) {
		this(P.plant()
			.lightLevel(state -> !onlyBottomIsLit || state.getValue(SHAPE) == TripleShape.BOTTOM ? light : 0)
			.offsetType(BlockBehaviour.OffsetType.XZ));
	}

	public BaseVineBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(SHAPE, TripleShape.BOTTOM));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateManager) {
		stateManager.add(SHAPE);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		Vec3 offset = state.getOffset(pos);
		return VOXEL_SHAPE.move(offset.x, offset.y, offset.z);
	}

	public boolean canGenerate(BlockState state, LevelReader world, BlockPos pos) {
		return isSupport(state, world, pos);
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		return isSupport(state, world, pos);
	}

	protected boolean isSupport(BlockState state, LevelReader world, BlockPos pos) {
		BlockState up = world.getBlockState(pos.above());
		return up.is(this) || up.is(BlockTags.LEAVES) || canSupportCenter(world, pos.above(), Direction.DOWN);
	}

	@Override
	public final BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction facing, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		if (!canSurvive(state, world, pos)) return Blocks.AIR.defaultBlockState();
		if (world.getBlockState(pos.below()).getBlock() != this) return state.setValue(SHAPE, TripleShape.BOTTOM);
		if (world.getBlockState(pos.above()).getBlock() != this) return state.setValue(SHAPE, TripleShape.TOP);
		return state.setValue(SHAPE, TripleShape.MIDDLE);
	}

	private boolean canGrow(LevelReader level, BlockPos pos) {
		BlockPos bottom = pos;
		while (level.getBlockState(bottom).getBlock() == this) bottom = bottom.below();
		if (!level.getBlockState(bottom).isAir()) return false;
		BlockPos top = pos;
		while (level.getBlockState(top).getBlock() == this) top = top.above();
		return top.getY() - bottom.getY() <= MAX_LENGTH;
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return canGrow(level, pos);
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return canGrow(level, pos);
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		TripleShape shape = level.getBlockState(pos.above()).getBlock() != this ? TripleShape.TOP : TripleShape.MIDDLE;
		BlocksHelper.setWithoutUpdate(level, pos, defaultBlockState().setValue(SHAPE, shape));
		while (level.getBlockState(pos).getBlock() == this) pos = pos.below();
		BlocksHelper.setWithUpdate(level, pos, defaultBlockState());
	}
}
