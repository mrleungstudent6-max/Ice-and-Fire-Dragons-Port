package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.BaseBlockNotFull;

import com.google.common.collect.Maps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import paulevs.edenring.EdenRing;
import paulevs.edenring.blocks.EdenBlockProperties.EdenPortalState;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EdenPortalBlock extends BaseBlockNotFull {
	public static final EnumProperty<EdenPortalState> EDEN_PORTAL = EdenBlockProperties.EDEN_PORTAL;
	private static final Map<EdenPortalState, VoxelShape> BOUNDS = Maps.newEnumMap(EdenPortalState.class);

	public EdenPortalBlock() {
		super(P.copy(Blocks.COPPER_BLOCK.weathering().unaffected()));
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
		stateManager.add(EDEN_PORTAL);
	}


	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		VoxelShape shape = BOUNDS.get(state.getValue(EDEN_PORTAL));
		return shape == null ? Shapes.block() : shape;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		Block drop = Blocks.COPPER_BLOCK.waxed().unaffected();
		if (state.getValue(EDEN_PORTAL) == EdenPortalState.PILLAR_TOP) drop = Blocks.AMETHYST_BLOCK;
		else if (state.getValue(EDEN_PORTAL) == EdenPortalState.CENTER_MIDDLE) drop = Blocks.GOLD_BLOCK;
		return Collections.singletonList(new ItemStack(drop));
	}

	static {
		BOUNDS.put(EdenPortalState.PILLAR_TOP, box(2, 0, 2, 14, 16, 14));
		BOUNDS.put(EdenPortalState.PILLAR_BOTTOM, Shapes.or(box(2, 8, 2, 14, 16, 14), box(0, 0, 0, 16, 8, 16)));
	}
}
