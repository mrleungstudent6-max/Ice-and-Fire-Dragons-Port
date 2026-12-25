package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;

import com.google.common.collect.Maps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public class SymbioticMoldBlock extends CeilPlantBlock {
	public SymbioticMoldBlock(int emission) {
		super(P.copy(Blocks.WARPED_ROOTS).lightLevel(state -> emission));
	}

	@Override
	public OffsetType getOffsetType() {
		return OffsetType.NONE;
	}
}
