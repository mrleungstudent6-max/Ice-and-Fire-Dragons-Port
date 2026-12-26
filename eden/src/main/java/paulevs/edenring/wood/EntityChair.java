package paulevs.edenring.wood;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** The seat of a chair block; mobs that walk into it sit down too, as in BCLib */
public class EntityChair extends Entity {
	public EntityChair(EntityType<? extends EntityChair> type, Level world) {
		super(type, world);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {}

	@Override
	public void tick() {
		if (!(this.level().getBlockState(this.blockPosition()).getBlock() instanceof AbstractChair)) {
			this.ejectPassengers();
			this.discard();
			return;
		}
		super.tick();
		if (this.level().isClientSide() || this.getControllingPassenger() instanceof Player) return;
		for (Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(0.7F, -0.01F, 0.7F), EntitySelector.pushableBy(this))) {
			if (entity.hasPassenger(this)) continue;
			if (this.getPassengers().isEmpty() && !entity.isPassenger() && entity instanceof LivingEntity && !(entity instanceof WaterAnimal) && !(entity instanceof Player)) {
				entity.startRiding(this);
			}
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {}

	@Override
	public boolean isAlive() {
		return !this.isRemoved();
	}

	@Override
	protected boolean canAddPassenger(Entity entity) {
		return this.getPassengers().isEmpty();
	}

	@Override
	public LivingEntity getControllingPassenger() {
		for (Entity e : getPassengers()) {
			if (e instanceof LivingEntity living) return living;
		}
		return null;
	}

	@Override
	public void push(Entity entity) {}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
		// a player sits 0.6 under this point, it was 0.35 until 1.20.1
		return new Vec3(0, 0.25, 0);
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
		if (player.isSecondaryUseActive()) return InteractionResult.PASS;
		if (!this.level().isClientSide()) return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean isPickable() {
		return !this.isRemoved();
	}
}
