package paulevs.edenring.lib;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Supplier;

/**
 * Block and item properties with their id. Since 1.21.2 the properties must know the id before the constructor runs; the
 * blocks of this mod make their own properties, so the id of the block that is being registered is kept here meanwhile.
 */
public final class P {
	private static ResourceKey<Block> block;
	private static ResourceKey<Item> item;

	private P() {}

	public static <T extends Block> T register(Identifier id, Supplier<T> factory) {
		ResourceKey<Block> outer = block;
		block = ResourceKey.create(Registries.BLOCK, id);
		try {
			return Registry.register(BuiltInRegistries.BLOCK, block, factory.get());
		}
		finally {
			block = outer;
		}
	}

	public static <T extends Item> T registerItem(Identifier id, Supplier<T> factory) {
		ResourceKey<Item> outer = item;
		item = ResourceKey.create(Registries.ITEM, id);
		try {
			return Registry.register(BuiltInRegistries.ITEM, item, factory.get());
		}
		finally {
			item = outer;
		}
	}

	private static Properties id(Properties properties) {
		return block == null ? properties : properties.setId(block);
	}

	public static Item.Properties item() {
		return new Item.Properties().setId(item);
	}

	public static Properties of() {
		return id(Properties.of());
	}

	public static Properties copy(BlockBehaviour source) {
		return id(Properties.ofFullCopy(source));
	}

	/** BCLib BehaviourBuilders.createPlant */
	public static Properties plant() {
		return of()
			.mapColor(MapColor.PLANT)
			.noOcclusion()
			.instabreak()
			.sound(BlockSoundSets.GRASS)
			.pushReaction(PushReaction.POPPED)
			.noCollision();
	}

	/** BCLib BehaviourBuilders.createWood */
	public static Properties wood(MapColor color) {
		return of()
			.mapColor(color)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F)
			.sound(BlockSoundSets.WOOD)
			.ignitedByLava();
	}

	public static Properties wood() {
		return wood(MapColor.WOOD);
	}
}
