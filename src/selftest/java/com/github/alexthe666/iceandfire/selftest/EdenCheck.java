package com.github.alexthe666.iceandfire.selftest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import paulevs.edenring.EdenRing;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenEntities;
import paulevs.edenring.registries.EdenItems;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Scene step "check": what depends on the mod loader, done in the world and written to {@code iceandfire.edendump}.check, the same file for each loader */
final class EdenCheck {
	private EdenCheck() {}

	private static boolean ours(ResourceLocation id) {
		return id.getNamespace().equals("edenring");
	}

	static void write(ServerPlayer player) throws Exception {
		JsonObject all = new JsonObject();
		ServerLevel level = player.serverLevel();
		all.add("tools", tools(level, player));
		all.add("fuel", fuel(level));
		all.add("compost", compost());
		all.add("books", books(level, player));
		all.add("block entities", blockEntities());
		all.add("ground", ground(level, player));
		all.add("data", data(level));
		all.add("biomes", biomes(level));
		all.add("gravity", gravity(level.getServer().getLevel(EdenRing.EDEN_RING_KEY)));
		JsonObject mob = new JsonObject();
		mob.addProperty("attributes", String.valueOf(DefaultAttributes.hasSupplier(EdenEntities.DISKWING)));
		mob.addProperty("health", String.valueOf(DefaultAttributes.getSupplier(EdenEntities.DISKWING).getValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)));
		mob.addProperty("placement", (SpawnPlacements.getPlacementType(EdenEntities.DISKWING) == SpawnPlacements.Type.NO_RESTRICTIONS) + " " + SpawnPlacements.getHeightmapType(EdenEntities.DISKWING));
		all.add("diskwing", mob);
		all.addProperty("portal", portal(level, player));
		Files.writeString(Path.of(System.getProperty("iceandfire.edendump") + ".check"), new GsonBuilder().setPrettyPrinting().create().toJson(all));
	}

	/** The player clicks every block with an axe, a shovel and a hoe */
	private static JsonObject tools(ServerLevel level, ServerPlayer player) {
		JsonObject o = new JsonObject();
		BlockPos pos = player.blockPosition().above(20);
		player.setShiftKeyDown(true);
		for (Block block : BuiltInRegistries.BLOCK) {
			if (!ours(BuiltInRegistries.BLOCK.getKey(block))) continue;
			StringBuilder b = new StringBuilder();
			for (Item tool : List.of(Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE)) {
				for (Direction face : List.of(Direction.UP, Direction.DOWN)) {
					level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_KNOWN_SHAPE);
					ItemStack stack = new ItemStack(tool);
					player.setItemInHand(InteractionHand.MAIN_HAND, stack);
					player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false));
					BlockState after = level.getBlockState(pos);
					if (after != block.defaultBlockState()) b.append(BuiltInRegistries.ITEM.getKey(tool).getPath()).append(' ').append(face).append(" -> ").append(after).append("; ");
				}
			}
			if (!b.isEmpty()) o.addProperty(BuiltInRegistries.BLOCK.getKey(block).getPath(), b.toString());
		}
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_KNOWN_SHAPE);
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		player.setShiftKeyDown(false);
		return o;
	}

	private static JsonObject fuel(ServerLevel level) throws Exception {
		JsonObject o = new JsonObject();
		FurnaceBlockEntity furnace = new FurnaceBlockEntity(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
		var method = AbstractFurnaceBlockEntity.class.getDeclaredMethod("getBurnDuration", ItemStack.class);
		method.setAccessible(true);
		for (Item item : BuiltInRegistries.ITEM) {
			ItemStack stack = new ItemStack(item);
			if (ours(BuiltInRegistries.ITEM.getKey(item))) o.addProperty(BuiltInRegistries.ITEM.getKey(item).getPath(), method.invoke(furnace, stack) + " " + AbstractFurnaceBlockEntity.isFuel(stack));
		}
		return o;
	}

	private static JsonObject compost() throws Exception {
		JsonObject o = new JsonObject();
		java.lang.reflect.Method neo = null;
		for (var method : ComposterBlock.class.getDeclaredMethods()) if (method.getName().equals("getValue")) neo = method;
		for (Item item : BuiltInRegistries.ITEM) {
			if (!ours(BuiltInRegistries.ITEM.getKey(item))) continue;
			float chance = neo == null ? ComposterBlock.COMPOSTABLES.getOrDefault(item, -1F) : (float) neo.invoke(null, new ItemStack(item));
			if (chance > 0) o.addProperty(BuiltInRegistries.ITEM.getKey(item).getPath(), chance);
		}
		return o;
	}

	private static JsonObject books(ServerLevel level, ServerPlayer player) {
		JsonObject o = new JsonObject();
		for (ResourceLocation id : level.getServer().getLootData().getKeys(LootDataType.TABLE)) {
			if (!id.getNamespace().equals("minecraft") || !id.getPath().startsWith("chests/")) continue;
			LootTable table = level.getServer().getLootData().getLootTable(id);
			int found = 0;
			int seeds = id.getPath().contains("underwater_ruin") || id.getPath().contains("shipwreck_map") ? 5 : 500; // each treasure map searches the world
			for (int seed = 1; seed <= seeds; seed++) if (table.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, player.position()).create(LootContextParamSets.CHEST), seed).stream().anyMatch(stack -> stack.is(EdenItems.GUIDE_BOOK))) found++;
			if (found > 0) o.addProperty(id.getPath(), found);
		}
		return o;
	}

	private static JsonObject blockEntities() {
		JsonObject o = new JsonObject();
		for (Block block : BuiltInRegistries.BLOCK) {
			ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
			if (!ours(id) || !(block instanceof EntityBlock entityBlock)) continue;
			StringBuilder b = new StringBuilder();
			for (BlockState state : block.getStateDefinition().getPossibleStates()) {
				var entity = entityBlock.newBlockEntity(BlockPos.ZERO, state);
				String line = entity == null ? "none " : BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(entity.getType()) + " " + entity.getType().isValid(state) + " ";
				if (b.indexOf(line) < 0) b.append(line);
			}
			if (block instanceof SignBlock sign) b.append(sign.type().name());
			o.addProperty(id.getPath(), b.toString());
		}
		return o;
	}

	/** Where the plants of both the mod and the game may stand */
	private static JsonObject ground(ServerLevel level, ServerPlayer player) {
		JsonObject o = new JsonObject();
		BlockPos pos = player.blockPosition().above(20);
		List<Block> grounds = List.of(EdenBlocks.EDEN_GRASS_BLOCK, EdenBlocks.EDEN_MYCELIUM, EdenBlocks.MOSSY_STONE, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.FARMLAND, Blocks.SAND, Blocks.STONE, Blocks.MYCELIUM, Blocks.OAK_LEAVES);
		for (Block block : BuiltInRegistries.BLOCK) {
			ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
			if (!ours(id) && !(id.getNamespace().equals("minecraft") && block instanceof net.minecraft.world.level.block.BushBlock)) continue;
			StringBuilder b = new StringBuilder();
			for (Block ground : grounds) {
				level.setBlock(pos.below(), ground.defaultBlockState(), Block.UPDATE_KNOWN_SHAPE);
				b.append(block.defaultBlockState().canSurvive(level, pos) ? 1 : 0);
			}
			if (b.indexOf("0") >= 0) o.addProperty(id.toString(), b.toString());
		}
		level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), Block.UPDATE_KNOWN_SHAPE);
		return o;
	}

	private static JsonObject data(ServerLevel level) {
		JsonObject o = new JsonObject();
		o.addProperty("recipes", level.getServer().getRecipeManager().getRecipeIds().filter(EdenCheck::ours).map(ResourceLocation::getPath).sorted().collect(Collectors.joining(" ")));
		o.addProperty("advancements", level.getServer().getAdvancements().getAllAdvancements().stream().map(net.minecraft.advancements.Advancement::getId).filter(EdenCheck::ours).map(ResourceLocation::getPath).sorted().collect(Collectors.joining(" ")));
		o.addProperty("loot", level.getServer().getLootData().getKeys(LootDataType.TABLE).stream().filter(EdenCheck::ours).map(ResourceLocation::getPath).sorted().collect(Collectors.joining(" ")));
		level.registryAccess().registries().sorted(java.util.Comparator.comparing(entry -> entry.key().location().toString())).forEach(entry -> {
			String ids = entry.value().keySet().stream().filter(EdenCheck::ours).map(ResourceLocation::getPath).sorted().collect(Collectors.joining(" "));
			if (!ids.isEmpty()) o.addProperty(entry.key().location().toString(), ids);
		});
		for (Item item : BuiltInRegistries.ITEM) {
			ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
			if (ours(id)) o.addProperty("item " + id.getPath(), item.builtInRegistryHolder().tags().map(tag -> tag.location().toString()).sorted().collect(Collectors.joining(" ")) + " | " + item.getMaxStackSize() + " " + item.getRarity(new ItemStack(item)));
		}
		return o;
	}

	/** What generates and spawns in each biome: added by each loader in its own way */
	private static JsonObject biomes(ServerLevel level) {
		JsonObject o = new JsonObject();
		var placed = level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
		level.registryAccess().registryOrThrow(Registries.BIOME).entrySet().stream().sorted(java.util.Comparator.comparing(entry -> entry.getKey().location().toString())).forEach(entry -> {
			var biome = entry.getValue();
			StringBuilder b = new StringBuilder();
			var steps = biome.getGenerationSettings().features();
			for (int i = 0; i < steps.size(); i++) {
				int step = i;
				steps.get(i).stream().map(feature -> step + ":" + placed.getKey(feature.value())).sorted().forEach(id -> b.append(id).append(' '));
			}
			for (var category : net.minecraft.world.entity.MobCategory.values()) {
				biome.getMobSettings().getMobs(category).unwrap().stream().map(spawn -> category.getName() + ":" + BuiltInRegistries.ENTITY_TYPE.getKey(spawn.type) + ":" + spawn.getWeight().asInt() + ":" + spawn.minCount + "-" + spawn.maxCount).sorted().forEach(id -> b.append(id).append(' '));
			}
			o.addProperty(entry.getKey().location().toString(), b.toString());
		});
		return o;
	}

	/** Falling for a second at some heights of the Eden Ring */
	private static JsonObject gravity(ServerLevel eden) {
		JsonObject o = new JsonObject();
		for (int y : new int[] {20, 60, 128, 190, 250}) {
			StringBuilder b = new StringBuilder();
			for (int kind = 0; kind < 3; kind++) {
				Entity entity = kind == 0 ? new ItemEntity(eden, 5000.5, y, 5000.5, new ItemStack(Items.STICK), 0, 0, 0) : EntityType.ZOMBIE.create(eden);
				entity.setPos(5000.5, y, 5000.5);
				entity.setDeltaMovement(Vec3.ZERO);
				if (entity instanceof Mob mob) mob.setPersistenceRequired();
				if (kind == 2) ((LivingEntity) entity).addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200));
				eden.getChunk(entity.blockPosition());
				for (int i = 0; i < 20; i++) entity.tick();
				if (entity instanceof LivingEntity) b.append(Math.round(entity.fallDistance * 1e3) / 1e3).append(' ');
				b.append(Math.round((entity.getY() - y) * 1e4) / 1e4).append(' ').append(Math.round(entity.getDeltaMovement().y * 1e4) / 1e4).append("; ");
			}
			o.addProperty("y " + y, b.toString());
		}
		return o;
	}

	/** Builds the frame above the player and lights it with a flint and steel */
	private static String portal(ServerLevel level, ServerPlayer player) throws Exception {
		BlockPos center = new BlockPos(100, 220, 100);
		var field = paulevs.edenring.world.EdenPortal.class.getDeclaredField("PRE_PORTAL");
		field.setAccessible(true);
		((java.util.Map<BlockPos, BlockState>) field.get(null)).forEach((offset, state) -> level.setBlock(center.offset(offset), state, Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS));
		ItemStack stack = new ItemStack(Items.FLINT_AND_STEEL);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		boolean before = paulevs.edenring.world.EdenPortal.checkOldPortal(level, center);
		var result = player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(center.below()), Direction.UP, center.below(), false));
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		return before + " -> " + paulevs.edenring.world.EdenPortal.checkOldPortal(level, center) + " " + result;
	}
}
