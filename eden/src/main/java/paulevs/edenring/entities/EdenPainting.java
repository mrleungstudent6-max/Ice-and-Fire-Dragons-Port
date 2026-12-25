package paulevs.edenring.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import paulevs.edenring.paintings.EdenPaintings;
import paulevs.edenring.paintings.PaintingInfo;
import paulevs.edenring.registries.EdenEntities;
import paulevs.edenring.registries.EdenItems;

import java.util.ArrayList;
import java.util.List;

public class EdenPainting extends HangingEntity {
	private static final EntityDataAccessor<Integer> DATA_RAW_ID = SynchedEntityData.defineId(EdenPainting.class, EntityDataSerializers.INT);

	public EdenPainting(EntityType<? extends EdenPainting> entityType, Level level) {
		super(entityType, level);
	}

	/** A random one of the largest paintings that fit */
	public EdenPainting(Level level, BlockPos blockPos, Direction direction) {
		super(EdenEntities.LIMPHIUM_PAINTING, level, blockPos);
		setDirection(direction);
		int cells = 0;
		List<PaintingInfo> fitting = new ArrayList<>();
		for (PaintingInfo info : EdenPaintings.getPaintings()) {
			setPainting(info);
			if (info.getCells() < cells || !survives()) continue;
			if (info.getCells() > cells) {
				cells = info.getCells();
				fitting.clear();
			}
			fitting.add(info);
		}
		if (!fitting.isEmpty()) setPainting(fitting.get(random.nextInt(fitting.size())));
	}

	public PaintingInfo getPainting() {
		return EdenPaintings.getPainting(getEntityData().get(DATA_RAW_ID));
	}

	public void setPainting(PaintingInfo info) {
		getEntityData().set(DATA_RAW_ID, info.getRawID());
		recalculateBoundingBox();
	}

	/** In pixels, 16 per block */
	public int getWidth() {
		return getPainting().getWidth();
	}

	public int getHeight() {
		return getPainting().getHeight();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DATA_RAW_ID, 0);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (DATA_RAW_ID.equals(accessor)) {
			recalculateBoundingBox();
			setOldPosAndRot();
		}
	}

	@Override
	public boolean canCollideWith(Entity entity) {
		return false;
	}

	@Override
	public void moveTo(double x, double y, double z, float yRot, float xRot) {
		setPos(x, y, z);
	}

	@Override
	protected void recalculateBoundingBox() {
		if (direction == null) return;
		AABB box = calculateBoundingBox(pos, direction);
		Vec3 center = box.getCenter();
		setPosRaw(center.x, center.y, center.z);
		setBoundingBox(box);
	}

	private AABB calculateBoundingBox(BlockPos pos, Direction direction) {
		int width = Math.max(1, getWidth() / 16);
		int height = Math.max(1, getHeight() / 16);
		Vec3 center = Vec3.atCenterOf(pos).relative(direction, -0.46875)
			.relative(direction.getCounterClockWise(), width % 2 == 0 ? 0.5 : 0.0)
			.relative(Direction.UP, height % 2 == 0 ? 0.5 : 0.0);
		double sizeX = direction.getAxis() == Direction.Axis.X ? 0.0625 : width;
		double sizeZ = direction.getAxis() == Direction.Axis.Z ? 0.0625 : width;
		return AABB.ofSize(center, sizeX, height, sizeZ);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag output) {
		super.addAdditionalSaveData(output);
		output.putString("PaintingInfo", getPainting().getId().toString());
		output.putInt("Facing", getDirection().get2DDataValue());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag input) {
		super.readAdditionalSaveData(input);
		ResourceLocation id = ResourceLocation.tryParse(input.getString("PaintingInfo"));
		PaintingInfo info = id == null ? null : EdenPaintings.getPainting(id);
		if (info != null) getEntityData().set(DATA_RAW_ID, info.getRawID());
		setDirection(Direction.from2DDataValue(input.getInt("Facing")));
	}

	@Override
	public void dropItem(@Nullable Entity causedBy) {
		if (!level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) return;
		playSound(SoundEvents.PAINTING_BREAK, 1.0F, 1.0F);
		if (causedBy instanceof Player player && player.hasInfiniteMaterials()) return;
		spawnAtLocation(EdenItems.LIMPHIUM_PAINTING);
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(EdenItems.LIMPHIUM_PAINTING);
	}

	@Override
	public void playPlacementSound() {
		playSound(SoundEvents.PAINTING_PLACE, 1.0F, 1.0F);
	}

	// as the game's own painting: the client gets the block and the side, not the middle of the painting, which is another block when it is 2 wide or high
	@Override
	public Vec3 trackingPosition() {
		return Vec3.atLowerCornerOf(getPos());
	}

	@Override
	public Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket() {
		return new ClientboundAddEntityPacket(this, getDirection().get3DDataValue(), getPos());
	}

	@Override
	public void recreateFromPacket(ClientboundAddEntityPacket packet) {
		super.recreateFromPacket(packet);
		setDirection(Direction.from3DDataValue(packet.getData()));
	}
}
