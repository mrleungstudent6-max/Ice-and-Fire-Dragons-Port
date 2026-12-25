package paulevs.edenring.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import paulevs.edenring.lib.BaseBlockNotFull;
import paulevs.edenring.lib.P;
import paulevs.edenring.registries.EdenEntities;

import java.util.List;

/** BCLib's furniture: a seat with an entity to ride */
public abstract class AbstractChair extends BaseBlockNotFull {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	protected final float height;

	public AbstractChair(Block baseMaterial, int height) {
		super(P.copy(baseMaterial).noOcclusion());
		this.height = (height - 3F) / 16F;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateManager) {
		stateManager.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	public InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (world.isClientSide() || player.isPassenger() || player.isSpectator()) return InteractionResult.FAIL;
		List<EntityChair> list = world.getEntitiesOfClass(EntityChair.class, new AABB(pos), entity -> true);
		EntityChair entity = list.isEmpty() ? createEntity(state, world, pos) : list.get(0);
		if (entity == null || entity.isVehicle()) return InteractionResult.FAIL;
		float yaw = state.getValue(FACING).getOpposite().toYRot();
		player.startRiding(entity, true, true);
		player.setYBodyRot(yaw);
		player.setYHeadRot(yaw);
		return InteractionResult.SUCCESS;
	}

	private EntityChair createEntity(BlockState state, Level world, BlockPos pos) {
		float yaw = state.getValue(FACING).getOpposite().toYRot();
		EntityChair entity = EdenEntities.CHAIR.create(world, EntitySpawnReason.TRIGGERED);
		entity.snapTo(pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5, yaw, 0);
		entity.setNoGravity(true);
		entity.setSilent(true);
		entity.setInvisible(true);
		entity.setYHeadRot(yaw);
		entity.setYBodyRot(yaw);
		return world.addFreshEntity(entity) ? entity : null;
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (state.hasProperty(BaseChair.TOP) && state.getValue(BaseChair.TOP)) return;
		createEntity(state, level, pos);
	}
}
