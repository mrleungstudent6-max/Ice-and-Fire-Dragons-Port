package paulevs.edenring.blocks;
import net.minecraft.data.worldgen.features.CaveFeatures;
import paulevs.edenring.lib.P;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableFeaturePlacerBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
	
public class EdenMossBlock extends BonemealableFeaturePlacerBlock {
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);
	
	public EdenMossBlock() {
		super(CaveFeatures.MOSS_PATCH_BONEMEAL, P.copy(Blocks.MOSS_BLOCK).sound(BlockSoundSets.MOSS).offsetType(OffsetType.NONE).noCollision());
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
	public BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction facing, BlockPos neighborPos, BlockState neighborState, RandomSource shapeRandom) {
		return canSurvive(state, world, pos) ? state : Blocks.AIR.defaultBlockState();
	}
}
