package paulevs.edenring.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import paulevs.edenring.lib.BlocksHelper;

public class BaseChair extends AbstractChair {
	private static final VoxelShape SHAPE_BOTTOM = box(3, 0, 3, 13, 16, 13);
	private static final VoxelShape SHAPE_TOP = box(3, 0, 3, 13, 6, 13);
	private static final VoxelShape COLLIDER = box(3, 0, 3, 13, 10, 13);
	public static final BooleanProperty TOP = BooleanProperty.create("top");

	public BaseChair(Block baseMaterial) {
		super(baseMaterial, 10);
		this.registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(TOP, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateManager) {
		stateManager.add(FACING, TOP);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return state.getValue(TOP) ? SHAPE_TOP : SHAPE_BOTTOM;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return state.getValue(TOP) ? Shapes.empty() : COLLIDER;
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		if (state.getValue(TOP)) return true;
		BlockState up = world.getBlockState(pos.above());
		return up.isAir() || (up.getBlock() == this && up.getValue(TOP));
	}

	@Override
	public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
		if (!world.isClientSide()) BlocksHelper.setWithUpdate(world, pos.above(), state.setValue(TOP, true));
	}

	@Override
	public BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction facing, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		BlockPos other = state.getValue(TOP) ? pos.below() : pos.above();
		return world.getBlockState(other).getBlock() == this ? state : Blocks.AIR.defaultBlockState();
	}

	@Override
	public InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		// the back of the chair is a part of the seat below
		if (state.getValue(TOP) && world.getBlockState(pos.below()).getBlock() == this) {
			pos = pos.below();
			state = world.getBlockState(pos);
		}
		return super.useItemOn(itemStack, state, world, pos, player, hand, hit);
	}

	@Override
	public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
		if (player.isCreative() && state.getValue(TOP) && world.getBlockState(pos.below()).getBlock() == this) {
			world.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
		}
		return super.playerWillDestroy(world, pos, state, player);
	}
}
