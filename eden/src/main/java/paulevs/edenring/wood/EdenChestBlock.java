package paulevs.edenring.wood;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import paulevs.edenring.lib.P;
import paulevs.edenring.registries.EdenBlockEntities;

public class EdenChestBlock extends ChestBlock {
	public EdenChestBlock(Block source) {
		super(() -> EdenBlockEntities.CHEST, P.copy(source).noOcclusion());
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new EdenChestBlockEntity(pos, state);
	}
}
