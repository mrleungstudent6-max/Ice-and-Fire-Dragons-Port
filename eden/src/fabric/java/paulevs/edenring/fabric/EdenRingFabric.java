package paulevs.edenring.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.level.storage.loot.LootPool;
import paulevs.edenring.EdenRing;
import paulevs.edenring.ModParts;
import paulevs.edenring.PartData;
import paulevs.edenring.wood.WoodSet;

public final class EdenRingFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		if (!ModParts.EDEN_RING) return;
		PartData.add("eden_ring", "Eden Ring");
		EdenRing.init();
		UseBlockCallback.EVENT.register(WoodSet::strip);
		LootTableEvents.MODIFY.register((key, table, source, registries) -> {
			LootPool.Builder books = EdenRing.guideBooks(key.identifier());
			if (books != null) table.withPool(books);
		});
	}
}
