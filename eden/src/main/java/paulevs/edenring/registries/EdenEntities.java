package paulevs.edenring.registries;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import paulevs.edenring.EdenRing;
import paulevs.edenring.entities.DiskwingEntity;
import paulevs.edenring.entities.EdenPainting;
import paulevs.edenring.entities.LightningRayEntity;
import paulevs.edenring.wood.EntityChair;

public class EdenEntities {
	// Living //
	public static final EntityType<DiskwingEntity> DISKWING = register("diskwing", EntityType.Builder.of(DiskwingEntity::new, MobCategory.AMBIENT).sized(0.9F, 0.25F));

	// Technical //
	public static final EntityType<LightningRayEntity> LIGHTNING_RAY = register("lightning_ray", EntityType.Builder.<LightningRayEntity>of(LightningRayEntity::new, MobCategory.MISC).noSummon().noLootTable().sized(1.0F, 1.0F));
	public static final EntityType<EdenPainting> LIMPHIUM_PAINTING = register("limphium_painting", EntityType.Builder.<EdenPainting>of(EdenPainting::new, MobCategory.MISC)
		.noSummon().noLootTable().sized(0.5F, 0.5F).updateInterval(Integer.MAX_VALUE).clientTrackingRange(10));
	public static final EntityType<EntityChair> CHAIR = register("chair", EntityType.Builder.<EntityChair>of(EntityChair::new, MobCategory.MISC).noSummon().noLootTable().sized(0.5F, 0.8F).fireImmune());

	public static void init() {
		FabricDefaultAttributeRegistry.register(DISKWING, DiskwingEntity.createMobAttributes());
		// the spawn rules of the original: at most 8 of them within 256 blocks
		SpawnPlacements.register(DISKWING, SpawnPlacementTypes.NO_RESTRICTIONS, Types.MOTION_BLOCKING, (type, level, reason, pos, random) ->
			level.getLevel().getEntitiesOfClass(DiskwingEntity.class, new AABB(pos).inflate(256, level.getHeight(), 256)).size() < 8);
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, EdenRing.makeID(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}
}
