package paulevs.edenring.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BaseTaburet extends AbstractChair {
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 10, 14);

	public BaseTaburet(Block baseMaterial) {
		super(baseMaterial, 9);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return SHAPE;
	}
}
