package com.github.alexthe666.iceandfire.entity.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Saving and loading: 1.21.5 still saves to a {@link CompoundTag}, the newer versions of this mod go through value outputs. The NBT is the same */
public final class Values {
	private Values() {}

	public static void put(CompoundTag output, String key, Tag tag) {
		output.put(key, tag);
	}

	@Nullable
	public static Tag get(CompoundTag input, String key) {
		return input.get(key);
	}

	public static boolean contains(CompoundTag input, String key) {
		return input.contains(key);
	}

	/** The compound under the key, or an empty one */
	public static CompoundTag compound(CompoundTag input, String key) {
		return input.getCompoundOrEmpty(key);
	}

	/** The list under the key, or an empty one */
	public static ListTag list(CompoundTag input, String key) {
		return get(input, key) instanceof ListTag list ? list : new ListTag();
	}

	/** An entity's save data as NBT (statues, dragon eggs, saved passengers) */
	public static CompoundTag save(Entity entity) {
		return entity.saveWithoutId(new CompoundTag());
	}

	/** Loads NBT saved by {@link #save} into an entity */
	public static void load(Entity entity, CompoundTag tag) {
		entity.load(tag);
	}

	/** 1.21.1's {@code ItemStack.save(registries, tag)}: the stack merged into the tag (same NBT) */
	public static Tag saveItem(HolderLookup.Provider registries, ItemStack stack, CompoundTag into) {
		return ItemStack.CODEC.encode(stack, registries.createSerializationContext(NbtOps.INSTANCE), into).getOrThrow();
	}

	/** 1.21.1's {@code ItemStack.parseOptional(registries, tag)} */
	public static ItemStack parseItem(HolderLookup.Provider registries, CompoundTag tag) {
		return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(ItemStack.EMPTY);
	}

	/** NBT written by a save method (an entity's additional data) */
	public static CompoundTag write(HolderLookup.Provider registries, java.util.function.Consumer<CompoundTag> writer) {
		CompoundTag output = new CompoundTag();
		writer.accept(output);
		return output;
	}

	/** NBT as the input of a load method */
	public static CompoundTag input(HolderLookup.Provider registries, CompoundTag tag) {
		return tag;
	}
}
