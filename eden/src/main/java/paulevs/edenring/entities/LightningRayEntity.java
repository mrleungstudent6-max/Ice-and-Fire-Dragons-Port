package paulevs.edenring.entities;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LightningRayEntity extends Entity {
	private static final com.mojang.serialization.Codec<Vec3> VEC3_CODEC = com.mojang.serialization.Codec.DOUBLE.listOf().comapFlatMap(
		list -> net.minecraft.Util.fixedSize(list, 3).map(l -> new Vec3(l.get(0), l.get(1), l.get(2))),
		vec -> java.util.List.of(vec.x, vec.y, vec.z)
	);
	private static final EntityDataAccessor<Float> DATA_DIR_X_ID = SynchedEntityData.defineId(LightningRayEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DATA_DIR_Y_ID = SynchedEntityData.defineId(LightningRayEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DATA_DIR_Z_ID = SynchedEntityData.defineId(LightningRayEntity.class, EntityDataSerializers.FLOAT);
	private static final int MAX_AGE = 8;
	
	private Vec3 direction;
	private int age;
	
	public LightningRayEntity(EntityType<?> entityType, Level level) {
		super(entityType, level);
		this.age = MAX_AGE;
	}

	@Override
	protected void defineSynchedData() {
		entityData.define(DATA_DIR_X_ID, 0F);
		entityData.define(DATA_DIR_Y_ID, 0F);
		entityData.define(DATA_DIR_Z_ID, 0F);
	}

	public void setEnd(Vec3 end) {
		direction = end.subtract(position());
		entityData.set(DATA_DIR_X_ID, (float) direction.x);
		entityData.set(DATA_DIR_Y_ID, (float) direction.y);
		entityData.set(DATA_DIR_Z_ID, (float) direction.z);
	}
	
	public void setDir(Vec3 direction) {
		this.direction = direction;
		entityData.set(DATA_DIR_X_ID, (float) direction.x);
		entityData.set(DATA_DIR_Y_ID, (float) direction.y);
		entityData.set(DATA_DIR_Z_ID, (float) direction.z);
	}
	
	public Vec3 getDir() {
		if (direction == null || level.isClientSide()) {
			float x = this.entityData.get(DATA_DIR_X_ID);
			float y = this.entityData.get(DATA_DIR_Y_ID);
			float z = this.entityData.get(DATA_DIR_Z_ID);
			direction = new Vec3(x, y, z);
		}
		return direction;
	}
	
	@Override
	protected void readAdditionalSaveData(CompoundTag input) {
		if (input.contains("direction")) VEC3_CODEC.parse(NbtOps.INSTANCE, input.get("direction")).result().ifPresent(this::setDir);
		age = input.contains("age") ? input.getInt("age") : MAX_AGE;
	}
	
	@Override
	protected void addAdditionalSaveData(CompoundTag output) {
		VEC3_CODEC.encodeStart(NbtOps.INSTANCE, getDir()).result().ifPresent(tag -> output.put("direction", tag));
		output.putInt("age", age);
	}
	
	@Override
	public boolean hurt(DamageSource source, float amount) {
		return false;
	}
	
	@Override
	public void tick() {
		super.tick();
		age--;
		if (age < 1) {
			this.remove(RemovalReason.DISCARDED);
		}
	}

	@Override
	public Packet<?> getAddEntityPacket() {
		return new ClientboundAddEntityPacket(this);
	}
}
