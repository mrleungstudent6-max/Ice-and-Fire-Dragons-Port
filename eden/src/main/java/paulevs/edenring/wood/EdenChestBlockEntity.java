package paulevs.edenring.wood;

import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import paulevs.edenring.registries.EdenBlockEntities;

public class EdenChestBlockEntity extends ChestBlockEntity {
	public EdenChestBlockEntity(BlockPos pos, BlockState state) {
		super(EdenBlockEntities.CHEST, pos, state);
	}

	/** The open lid and the other half are outside this block, as for the chest of the game */
	@Override
	public AABB getRenderBoundingBox() {
		BlockPos pos = getBlockPos();
		return new AABB(pos.getX() - 1, pos.getY(), pos.getZ() - 1, pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
	}
}
