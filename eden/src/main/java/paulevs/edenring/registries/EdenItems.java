package paulevs.edenring.registries;

import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import paulevs.edenring.EdenRing;
import paulevs.edenring.wood.EdenChestBlock;
import paulevs.edenring.wood.EdenChestItem;
import paulevs.edenring.blocks.BalloonMushroomBlock;
import paulevs.edenring.items.BalloonMushroomBlockItem;
import paulevs.edenring.items.EdenPaintingItem;
import paulevs.edenring.items.GuideBookItem;
import paulevs.edenring.lib.BaseLeavesBlock;
import paulevs.edenring.lib.P;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class EdenItems {
	/** Apart from EdenItems: the blocks register their items while this class itself may still be loading */
	private static final class Early {
		private static final List<Item> ALL = new ArrayList<>();
	}

	public static final Item GUIDE_BOOK = register("guide_book", () -> new GuideBookItem(P.item().stacksTo(16)));
	public static final Item LIMPHIUM_LEAF = register("limphium_leaf", () -> new Item(P.item()));
	public static final Item LIMPHIUM_LEAF_DRYED = register("limphium_leaf_dryed", () -> new Item(P.item()));
	public static final Item LIMPHIUM_PAINTING = register("limphium_painting", () -> new EdenPaintingItem(EdenEntities.LIMPHIUM_PAINTING, P.item()));
	public static final Item SPAWN_EGG_DISKWING = register("spawn_egg_diskwing", () -> new SpawnEggItem(EdenEntities.DISKWING, 0xFFFFFF, 0xFFFFFF, P.item()));
	public static final Item ASTRALLIUM = register("astrallium", () -> new Item(P.item()));
	public static final Item ASTRALLIUM_INGOT = register("astrallium_ingot", () -> new Item(P.item()));

	public static void init() {
		ComposterBlock.COMPOSTABLES.put(LIMPHIUM_LEAF, 0.3F);
		ComposterBlock.COMPOSTABLES.put(LIMPHIUM_LEAF_DRYED, 0.3F);
	}

	public static List<Item> getModItems() {
		return Early.ALL;
	}

	private static <T extends Item> T register(String name, Supplier<T> factory) {
		T item = P.registerItem(EdenRing.makeID(name), factory);
		Early.ALL.add(item);
		return item;
	}

	static void registerBlockItem(String name, Block block, boolean compostable) {
		registerBlockItem(name, () -> {
			Item.Properties properties = P.item();
			if (block instanceof EdenChestBlock) return new EdenChestItem(block, properties);
			return block instanceof BalloonMushroomBlock ? new BalloonMushroomBlockItem(block, properties) : new BlockItem(block, properties);
		}, block);
		// 10%: less than any vanilla plant
		if (block instanceof BaseLeavesBlock || compostable) ComposterBlock.COMPOSTABLES.put(Item.BY_BLOCK.get(block), block instanceof BaseLeavesBlock ? 0.3F : 0.1F);
	}

	/** @param blocks the blocks this item stands for (a sign has two) */
	public static void registerBlockItem(String name, Supplier<? extends BlockItem> factory, Block... blocks) {
		BlockItem item = register(name, factory::get);
		item.registerBlocks(Item.BY_BLOCK, item);
	}
}
