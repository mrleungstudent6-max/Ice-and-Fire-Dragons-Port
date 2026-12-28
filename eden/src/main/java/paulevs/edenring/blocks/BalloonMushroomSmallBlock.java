package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.FeatureSaplingBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import java.util.Random;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenFeatures;

@SuppressWarnings("all")
public class BalloonMushroomSmallBlock extends FeatureSaplingBlock {
	private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 8, 12);
	
	public BalloonMushroomSmallBlock() {
		super(P.plant()
			.noCollission()
			.instabreak()
			.sound(SoundType.GRASS),
			(level, pos, state, rnd) -> EdenFeatures.placeInWorld(EdenFeatures.BALLOON_MUSHROOM_TREE, level, pos, rnd)
		);
	}
	
	@Override
	public OffsetType getOffsetType() {
		return OffsetType.XZ;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		Vec3 vec3d = state.getOffset(view, pos);
		return SHAPE.move(vec3d.x, vec3d.y, vec3d.z);
	}
	
	@Override
	protected boolean mayPlaceOn(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
		return blockState.is(EdenBlocks.EDEN_MYCELIUM);
	}
	
	/** Forge asks the ground first and lets every plant stand on grass, dirt and farmland. */
	@Override
	public boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
		return mayPlaceOn(level.getBlockState(pos.below()), level, pos.below());
	}
	
	@Override
	public void advanceTree(ServerLevel level, BlockPos pos, BlockState blockState, Random random) {
		BlockPos start = getStart(level, pos);
		if (start == null) {
			super.advanceTree(level, pos, blockState, random);
			return;
		};
		EdenFeatures.placeInWorld(EdenFeatures.OLD_BALLOON_MUSHROOM_TREE, level, start, random);
	}
	
	private BlockPos getStart(ServerLevel level, BlockPos pos) {
		MutableBlockPos p = pos.mutable();
		if (hasSquare(level, p)) return p;
		if (hasSquare(level, p.setX(pos.getX() - 1))) return p;
		if (hasSquare(level, p.setZ(pos.getZ() - 1))) return p;
		if (hasSquare(level, p.setX(pos.getX()))) return p;
		return null;
	}
	
	private boolean hasSquare(ServerLevel level, BlockPos pos) {
		MutableBlockPos p = pos.mutable();
		if (!level.getBlockState(p).is(this)) return false;
		if (!level.getBlockState(p.setX(pos.getX() + 1)).is(this)) return false;
		if (!level.getBlockState(p.setZ(pos.getZ() + 1)).is(this)) return false;
		if (!level.getBlockState(p.setX(pos.getX())).is(this)) return false;
		return true;
	}
}
