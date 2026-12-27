package paulevs.edenring.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import paulevs.edenring.EdenRing;
import paulevs.edenring.blocks.entities.EdenPortalBlockEntity;
import paulevs.edenring.platform.EdenPlatform;
import paulevs.edenring.wood.EdenChestBlockEntity;

public class EdenBlockEntities {
	public static final BlockEntityType<EdenPortalBlockEntity> EDEN_PORTAL = register("eden_portal", EdenPlatform.blockEntityType(EdenPortalBlockEntity::new, EdenBlocks.PORTAL_CENTER));
	public static final BlockEntityType<EdenChestBlockEntity> CHEST = register("chest", EdenPlatform.blockEntityType(EdenChestBlockEntity::new,
		EdenBlocks.AURITIS_MATERIAL.getBlock("chest"), EdenBlocks.BALLOON_MUSHROOM_MATERIAL.getBlock("chest"),
		EdenBlocks.PULSE_TREE_MATERIAL.getBlock("chest"), EdenBlocks.BRAIN_TREE_MATERIAL.getBlock("chest")));

	private static <T extends BlockEntity> BlockEntityType<T> register(String id, BlockEntityType<T> type) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, EdenRing.makeID(id), type);
	}

	public static void init() {}
}
