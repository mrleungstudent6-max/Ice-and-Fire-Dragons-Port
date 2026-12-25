package paulevs.edenring.blocks;
import net.minecraft.world.level.LevelAccessor;
import paulevs.edenring.lib.P;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MossBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
	
public class EdenMossBlock extends MossBlock {
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);
	
	public EdenMossBlock() {
		super(P.copy(Blocks.MOSS_BLOCK).sound(SoundType.MOSS).noCollission());
	}
	
	@Override
	public OffsetType getOffsetType() {
		return OffsetType.NONE;
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		BlockPos below = pos.below();
		BlockState down = world.getBlockState(below);
		return down.isFaceSturdy(world, below, Direction.UP) || down.is(BlockTags.LEAVES);
	}
	
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return SHAPE;
	}
	
	@Override
	public BlockState updateShape(BlockState state, Direction facing, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		return canSurvive(state, world, pos) ? state : Blocks.AIR.defaultBlockState();
	}
}
