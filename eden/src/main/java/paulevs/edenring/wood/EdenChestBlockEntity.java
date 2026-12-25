package paulevs.edenring.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import paulevs.edenring.registries.EdenBlockEntities;

public class EdenChestBlockEntity extends ChestBlockEntity {
	public EdenChestBlockEntity(BlockPos pos, BlockState state) {
		super(EdenBlockEntities.CHEST, pos, state);
	}
}
