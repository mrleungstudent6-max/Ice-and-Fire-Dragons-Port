package paulevs.edenring.entities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LightningRayEntity extends Entity {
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
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DATA_DIR_X_ID, 0F);
		builder.define(DATA_DIR_Y_ID, 0F);
		builder.define(DATA_DIR_Z_ID, 0F);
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
		if (direction == null || level().isClientSide()) {
			float x = this.entityData.get(DATA_DIR_X_ID);
			float y = this.entityData.get(DATA_DIR_Y_ID);
			float z = this.entityData.get(DATA_DIR_Z_ID);
			direction = new Vec3(x, y, z);
		}
		return direction;
	}
	
	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		input.read("direction", Vec3.CODEC).ifPresent(this::setDir);
		age = input.getIntOr("age", MAX_AGE);
	}
	
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.store("direction", Vec3.CODEC, getDir());
		output.putInt("age", age);
	}
	
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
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
}
