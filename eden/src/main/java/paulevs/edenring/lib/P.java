package paulevs.edenring.lib;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

import java.util.function.Supplier;

/** Block and item properties. From 1.21.2 on they must know the id before the constructor runs, which is kept here there */
public final class P {
	private P() {}

	/** Registry.register of the game, which Forge does not allow for the registries it has taken over */
	@SuppressWarnings("unchecked")
	public static <V, T extends V> T add(Registry<V> registry, ResourceLocation id, T value) {
		ForgeRegistry<V> forge = RegistryManager.ACTIVE.getRegistry((ResourceKey<? extends Registry<V>>) registry.key());
		if (forge == null) return Registry.register(registry, id, value);
		forge.register(id, value);
		return value;
	}

	public static <T extends Block> T register(ResourceLocation id, Supplier<T> factory) {
		return P.add(BuiltInRegistries.BLOCK, id, factory.get());
	}

	public static <T extends Item> T registerItem(ResourceLocation id, Supplier<T> factory) {
		return P.add(BuiltInRegistries.ITEM, id, factory.get());
	}

	public static Item.Properties item() {
		return new Item.Properties();
	}

	public static Properties of() {
		return Properties.of();
	}

	public static Properties copy(BlockBehaviour source) {
		return Properties.copy(source);
	}

	/** BCLib BehaviourBuilders.createPlant */
	public static Properties plant() {
		return of()
			.mapColor(MapColor.PLANT)
			.noOcclusion()
			.instabreak()
			.sound(SoundType.GRASS)
			.pushReaction(PushReaction.DESTROY)
			.noCollission();
	}

	/** BCLib BehaviourBuilders.createWood */
	public static Properties wood(MapColor color) {
		return of()
			.mapColor(color)
			.instrument(NoteBlockInstrument.BASS)
			.strength(2.0F)
			.sound(SoundType.WOOD)
			.ignitedByLava();
	}

	public static Properties wood() {
		return wood(MapColor.WOOD);
	}
}
