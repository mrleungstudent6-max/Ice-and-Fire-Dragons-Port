package paulevs.edenring.lib;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A sapling that grows into a feature of the mod */
public class FeatureSaplingBlock extends SaplingBlock {
	@FunctionalInterface
	public interface FeatureSupplier {
		boolean grow(ServerLevel level, BlockPos pos, BlockState state, RandomSource random);
	}

	private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 14, 12);
	private final FeatureSupplier feature;

	public FeatureSaplingBlock(FeatureSupplier feature) {
		this(P.plant().randomTicks(), feature);
	}

	public FeatureSaplingBlock(Properties properties, FeatureSupplier feature) {
		super(TreeGrower.OAK, properties);
		this.feature = feature;
	}

	@Override
	public BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction facing, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		return canSurvive(state, world, pos) ? state : Blocks.AIR.defaultBlockState();
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return random.nextInt(16) == 0;
	}

	@Override
	public void advanceTree(ServerLevel world, BlockPos pos, BlockState blockState, RandomSource random) {
		if (blockState.getValue(STAGE) == 0) {
			world.setBlock(pos, blockState.cycle(STAGE), Block.UPDATE_INVISIBLE);
			return;
		}
		BlockState emptyState = world.getFluidState(pos).createLegacyBlock();
		world.setBlock(pos, emptyState, Block.UPDATE_INVISIBLE);
		if (feature.grow(world, pos, blockState, random)) {
			if (world.getBlockState(pos) == emptyState) world.sendBlockUpdated(pos, blockState, emptyState, 2);
		}
		else {
			world.setBlock(pos, blockState, Block.UPDATE_INVISIBLE);
		}
	}

	@Override
	public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		this.tick(state, world, pos, random);
	}

	@Override
	public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		super.tick(state, world, pos, random);
		if (random.nextInt(16) == 0) advanceTree(world, pos, state, random);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return SHAPE;
	}
}
