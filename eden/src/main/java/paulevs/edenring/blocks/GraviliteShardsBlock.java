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

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class GraviliteShardsBlock extends BaseAttachedBlock {
	private static final EnumMap<Direction, VoxelShape> BOUNDING_SHAPES = Maps.newEnumMap(Direction.class);
	
	public GraviliteShardsBlock() {
		super(P.copy(Blocks.AMETHYST_CLUSTER).lightLevel(state -> 15).noCollission().noOcclusion());
	}
	
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return BOUNDING_SHAPES.get(state.getValue(FACING));
	}
	
	
	
	
	static {
		BOUNDING_SHAPES.put(Direction.UP, box(2, 0, 2, 14, 15, 14));
		BOUNDING_SHAPES.put(Direction.DOWN, box(2, 1, 2, 14, 16, 14));
		BOUNDING_SHAPES.put(Direction.NORTH, box(2, 2, 1, 14, 14, 16));
		BOUNDING_SHAPES.put(Direction.SOUTH, box(2, 2, 0, 14, 14, 15));
		BOUNDING_SHAPES.put(Direction.WEST, box(1, 2, 2, 16, 14, 14));
		BOUNDING_SHAPES.put(Direction.EAST, box(0, 2, 2, 15, 14, 14));
	}
}
