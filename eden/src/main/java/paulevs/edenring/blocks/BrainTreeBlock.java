package paulevs.edenring.blocks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import java.util.Set;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.BaseBlock;
import paulevs.edenring.lib.MHelper;
import net.minecraft.world.level.redstone.Orientation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import paulevs.edenring.EdenRing;
import paulevs.edenring.entities.LightningRayEntity;
import paulevs.edenring.registries.EdenEntities;
import paulevs.edenring.registries.EdenSounds;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BrainTreeBlock extends BaseBlock {
	public static final BooleanProperty	ACTIVE = EdenBlockProperties.ACTIVE;
	public static final BooleanProperty	POWERED = BlockStateProperties.POWERED;
	/** Armour that keeps the lightning out, a quarter for each piece */
	private static final Set<ResourceKey<EquipmentAsset>> PROTECTIVE = Set.of(
		EquipmentAssets.CHAINMAIL, EquipmentAssets.IRON, EquipmentAssets.GOLD, EquipmentAssets.NETHERITE
	);
	
	public BrainTreeBlock(MapColor color) {
		super(P.copy(Blocks.COPPER_BLOCK.weathering().unaffected()).mapColor(color).lightLevel(state -> state.getValue(ACTIVE) ? 15 : 0).randomTicks());
		this.registerDefaultState(this.getStateDefinition().any().setValue(ACTIVE, false).setValue(POWERED, false));
	}
	
	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
		stateManager.add(ACTIVE, POWERED);
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockPos pos = ctx.getClickedPos();
		Level level = ctx.getLevel();
		BlockState state = defaultBlockState();
		if (level.getBestNeighborSignal(pos) > 0) {
			state = state.setValue(ACTIVE, true).setValue(POWERED, true);
		}
		return state;
	}
	
	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, Orientation orientation, boolean bl) {
		boolean hasSignal = level.getBestNeighborSignal(pos) > 0;
		boolean powered = state.getValue(POWERED);
		if (hasSignal && !powered) {
			level.setBlockAndUpdate(pos, state.setValue(ACTIVE, true).setValue(POWERED, true));
		}
		else if (!hasSignal && powered) {
			level.setBlockAndUpdate(pos, defaultBlockState());
		}
	}
	
	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(ACTIVE)) {
			hitLighting(level, random, pos);
			if (!state.getValue(POWERED)) {
				level.setBlockAndUpdate(pos, state.setValue(ACTIVE, false));
			}
		}
		else if (random.nextInt(4) == 0) {
			level.setBlockAndUpdate(pos, state.setValue(ACTIVE, true));
			Vec3i[] offsets = MHelper.getOffsets(random);
			MutableBlockPos p = new MutableBlockPos();
			for (Vec3i offset: offsets) {
				p.set(pos).move(offset);
				BlockState sideBlock = level.getBlockState(p);
				if (sideBlock.getBlock() instanceof BrainTreeBlock && sideBlock.getValue(ACTIVE) && !sideBlock.getValue(POWERED)) {
					level.setBlockAndUpdate(p, sideBlock.setValue(ACTIVE, false));
					hitLighting(level, random, p);
				}
			}
		}
	}
	
	@Deprecated
	private void hitLighting(ServerLevel world, RandomSource random, BlockPos pos) {
		List<LivingEntity> entities = world.getNearbyEntities(LivingEntity.class, TargetingConditions.forNonCombat(), null, new AABB(pos).inflate(16, 16, 16));
		if (!entities.isEmpty()) {
			LivingEntity entity = entities.get(random.nextInt(entities.size()));
			
			if (entity instanceof Player && ((Player) entity).isCreative()) {
				return;
			}
			
			MutableBlockPos mpos = pos.mutable();
			float dx = (float) (entity.getX() - pos.getX() - 0.5);
			float dy = (float) (entity.getY() - pos.getY() - 0.5);
			float dz = (float) (entity.getZ() - pos.getZ() - 0.5);
			float ax = Mth.abs(dx);
			float ay = Mth.abs(dy);
			float az = Mth.abs(dz);
			float max = MHelper.max(ax, ay, az);
			int count = Mth.ceil(max);
			dx /= count;
			dy /= count;
			dz /= count;
			
			boolean hit = true;
			for (int i = 2; i < count; i++) {
				mpos.set(pos.getX() + dx * i, pos.getY() + dy * i, pos.getZ() + dz * i);
				BlockState blockState = world.getBlockState(mpos);
				if (blockState.isSolid() && !(blockState.getBlock() instanceof BrainTreeBlock)) {
					hit = false;
					break;
				}
			}
			
			if (hit) {
				LightningRayEntity lightningRay = EdenEntities.LIGHTNING_RAY.create(world, EntitySpawnReason.TRIGGERED);
				lightningRay.teleportTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
				lightningRay.setEnd(entity.position());
				world.addFreshEntity(lightningRay);
				
				world.playLocalSound(
					entity.getX(),
					entity.getY(),
					entity.getZ(),
					SoundEvents.LIGHTNING_BOLT_IMPACT,
					SoundSource.WEATHER,
					MHelper.randRange(1.0F, 5.0F, random),
					MHelper.randRange(0.5F, 1.5F, random),
					false
				);
				
				if (entity.isInvulnerable()) {
					return;
				}
				
				float resistance = 0;
				for (EquipmentSlot slot : EquipmentSlot.VALUES) {
					if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
					Equippable equippable = entity.getItemBySlot(slot).get(DataComponents.EQUIPPABLE);
					if (equippable != null && equippable.assetId().filter(PROTECTIVE::contains).isPresent()) {
						resistance += 0.25F;
					}
				}
				
				if (resistance < 1) {
					entity.hurtServer(world, world.damageSources().lightningBolt(), (1 - resistance) * 3F);
				}
			}
		}
	}

	
	
	@Override
	public void animateTick(BlockState blockState, Level level, BlockPos blockPos, RandomSource random) {
		if (!blockState.getValue(ACTIVE)) {
			return;
		}
		
		if (random.nextInt(24) == 0) {
			level.playLocalSound(
				blockPos.getX() + 0.5,
				blockPos.getY() + 0.5,
				blockPos.getZ() + 0.5,
				EdenSounds.BLOCK_ELECTRIC,
				SoundSource.BLOCKS,
				MHelper.randRange(1.0F, 5.0F, random),
				MHelper.randRange(0.5F, 1.5F, random),
				false
			);
		}
		
		int side = random.nextInt(3);
		float dx = side == 0 ? random.nextFloat() : random.nextInt(2) * 1.01F - 0.005F;
		float dy = side == 1 ? random.nextFloat() : random.nextInt(2) * 1.01F - 0.005F;
		float dz = side == 2 ? random.nextFloat() : random.nextInt(2) * 1.01F - 0.005F;
		float l = MHelper.length(dx - 0.5F, dy - 0.5F, dz - 0.5F);
		float sx = (dx - 0.5F) / l;
		float sy = (dy - 0.5F) / l;
		float sz = (dz - 0.5F) / l;
		
		level.addParticle(ParticleTypes.ELECTRIC_SPARK, blockPos.getX() + dx, blockPos.getY() + dy, blockPos.getZ() + dz, sx, sy, sz);
	}
}
