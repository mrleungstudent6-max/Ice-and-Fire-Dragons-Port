package paulevs.edenring.lib;

import net.minecraft.world.level.material.Material;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Supplier;

/** Block and item properties. From 1.21.2 on they must know the id before the constructor runs, which is kept here there */
public final class P {
	private P() {}

	public static <T extends Block> T register(ResourceLocation id, Supplier<T> factory) {
		return Registry.register(BuiltInRegistries.BLOCK, id, factory.get());
	}

	public static <T extends Item> T registerItem(ResourceLocation id, Supplier<T> factory) {
		return Registry.register(BuiltInRegistries.ITEM, id, factory.get());
	}

	public static Item.Properties item() {
		return new Item.Properties();
	}

	public static Properties of(Material material) {
		return Properties.of(material);
	}

	public static Properties copy(BlockBehaviour source) {
		return Properties.copy(source);
	}

	/** BCLib BehaviourBuilders.createPlant */
	public static Properties plant() {
		return plant(Material.PLANT);
	}

	/** @param material REPLACEABLE_PLANT: a block placed there takes its place */
	public static Properties plant(Material material) {
		return of(material)
			.noOcclusion()
			.instabreak()
			.sound(SoundType.GRASS)
			.noCollission();
	}

	/** BCLib BehaviourBuilders.createWood */
	public static Properties wood(MaterialColor color) {
		return of(Material.WOOD)
			.color(color)
			.strength(2.0F)
			.sound(SoundType.WOOD);
	}

	public static Properties wood() {
		return wood(MaterialColor.WOOD);
	}
}
