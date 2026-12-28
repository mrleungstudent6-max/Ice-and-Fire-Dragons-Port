package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.BaseAttachedBlock;

import com.google.common.collect.Maps;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import paulevs.edenring.EdenRing;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class GraviliteLanternBlock extends BaseAttachedBlock {
	private static final EnumMap<Direction, VoxelShape> BOUNDING_SHAPES = Maps.newEnumMap(Direction.class);
	
	public GraviliteLanternBlock() {
		super(P.copy(Blocks.LANTERN).requiresCorrectToolForDrops().lightLevel(state -> 15));
		registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.UP));
	}
	
	
	
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return BOUNDING_SHAPES.get(state.getValue(FACING));
	}
	
	static {
		BOUNDING_SHAPES.put(Direction.UP, box(4, 0, 4, 12, 8, 12));
		BOUNDING_SHAPES.put(Direction.DOWN, box(4, 8, 4, 12, 16, 12));
		BOUNDING_SHAPES.put(Direction.NORTH, box(4, 4, 8, 12, 12, 16));
		BOUNDING_SHAPES.put(Direction.SOUTH, box(4, 4, 0, 12, 12, 8));
		BOUNDING_SHAPES.put(Direction.WEST, box(8, 4, 4, 16, 12, 12));
		BOUNDING_SHAPES.put(Direction.EAST, box(0, 4, 4, 8, 12, 12));
	}
}
