package paulevs.edenring.blocks;
import paulevs.edenring.lib.BaseRotatedPillarBlock;
import paulevs.edenring.lib.P;

import com.google.common.collect.Maps;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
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

public class GraviliteTallLanternBlock extends BaseRotatedPillarBlock {
	private static final EnumMap<Axis, VoxelShape> BOUNDING_SHAPES = Maps.newEnumMap(Axis.class);
	
	public GraviliteTallLanternBlock() {
		super(P.copy(Blocks.LANTERN).requiresCorrectToolForDrops().lightLevel(state -> 15));
	}
	
	
	
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return BOUNDING_SHAPES.get(state.getValue(AXIS));
	}
	
	static {
		BOUNDING_SHAPES.put(Axis.X, box(0, 4, 4, 16, 12, 12));
		BOUNDING_SHAPES.put(Axis.Y, box(4, 0, 4, 12, 16, 12));
		BOUNDING_SHAPES.put(Axis.Z, box(4, 4, 0, 12, 12, 16));
	}
}
