package paulevs.edenring.selftest;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.nio.file.Files;
import java.nio.file.Path;

/** With {@code iceandfire.edendump}: the values of every Eden Ring block and state to a file, to compare with the original mod's */
final class EdenDump {
	private EdenDump() {}

	/** Called in the world: tags and item components are bound there */
	static void write() {
		String file = System.getProperty("iceandfire.edendump");
		if (file == null) return;
		try {
			Files.writeString(Path.of(file), new GsonBuilder().setPrettyPrinting().create().toJson(dump()));
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
	}

	/** The chances to catch fire and to burn away, as the fire block of the game sees them (private there, and its names differ in a Fabric game) */
	private static String fire(BlockState state) {
		StringBuilder b = new StringBuilder();
		try {
			for (var method : net.minecraft.world.level.block.FireBlock.class.getDeclaredMethods()) {
				if (method.getReturnType() != int.class || method.getParameterCount() != 1 || method.getParameterTypes()[0] != BlockState.class || java.lang.reflect.Modifier.isStatic(method.getModifiers())) continue;
				method.setAccessible(true);
				b.append(method.getName()).append(' ').append(method.invoke(net.minecraft.world.level.block.Blocks.FIRE, state)).append(' ');
			}
		} catch (ReflectiveOperationException e) {
			return e.toString();
		}
		return java.util.Arrays.stream(b.toString().split("(?<=\\d) ")).sorted().collect(java.util.stream.Collectors.joining(", "));
	}

	private static double r(double d) {
		return Math.round(d * 1e4) / 1e4;
	}

	private static <T extends Comparable<T>> String name(Property<T> p, BlockState s) {
		return p.getName(s.getValue(p));
	}

	private static String key(BlockState s) {
		StringBuilder b = new StringBuilder();
		for (Property<?> p : s.getProperties()) b.append(b.isEmpty() ? "" : ",").append(p.getName()).append('=').append(name(p, s));
		return b.toString();
	}

	private static String shape(VoxelShape s) {
		StringBuilder b = new StringBuilder();
		for (var a : s.toAabbs()) b.append(r(a.minX)).append(' ').append(r(a.minY)).append(' ').append(r(a.minZ)).append(' ').append(r(a.maxX)).append(' ').append(r(a.maxY)).append(' ').append(r(a.maxZ)).append(';');
		return b.toString();
	}

	/** What the game computed before the tags blocks_motion and washed_away_by_fluids (26.3) */
	private static void solid(JsonObject o, BlockState s) {
		VoxelShape shape;
		try {
			shape = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
		} catch (RuntimeException e) {
			o.addProperty("solid", "?");
			return;
		}
		o.addProperty("solid", !shape.isEmpty() && (shape.bounds().getSize() >= 0.7291666666666666 || shape.bounds().getYsize() >= 1));
		o.addProperty("dynamic", s.getBlock().hasDynamicShape());
		o.addProperty("tag", s.is(net.minecraft.tags.BlockTags.BLOCKS_MOTION));
		o.addProperty("washed", s.is(net.minecraft.tags.BlockTags.WASHED_AWAY_BY_FLUIDS));
		o.addProperty("replaceable", s.is(net.minecraft.tags.BlockTags.REPLACEABLE));
	}

	private static JsonObject dump() {
		JsonObject out = new JsonObject();
		BlockGetter e = EmptyBlockGetter.INSTANCE;
		BlockPos z = BlockPos.ZERO;
		for (Block b : BuiltInRegistries.BLOCK) {
			var id = BuiltInRegistries.BLOCK.getKey(b);
			if (!id.getNamespace().equals("edenring") && !id.getNamespace().equals("iceandfire")) continue;
			JsonObject o = new JsonObject();
			out.add((id.getNamespace().equals("iceandfire") ? "iaf:" : "") + id.getPath(), o);
			o.addProperty("class", b.getClass().getName());
			solid(o, b.defaultBlockState());
			o.addProperty("friction", r(b.getFriction()));
			o.addProperty("speed", r(b.getSpeedFactor()));
			o.addProperty("resist", r(b.getExplosionResistance()));
			o.addProperty("loot", b.getLootTable().map(k -> k.identifier().toString()).orElse("minecraft:empty"));
			o.addProperty("default", key(b.defaultBlockState()));
			o.addProperty("fire", fire(b.defaultBlockState()));
			JsonObject states = new JsonObject();
			o.add("states", states);
			for (BlockState s : b.getStateDefinition().getPossibleStates()) {
				JsonObject x = new JsonObject();
				states.add(key(s), x);
				x.addProperty("light", s.getLightEmission());
				x.addProperty("hard", r(s.getDestroySpeed(e, z)));
				x.addProperty("tool", s.requiresCorrectToolForDrops());
				x.addProperty("sound", s.getSounds().map(k -> k.identifier().toString()).orElse("none"));
				x.addProperty("map", s.getMapColor(e, z).id);
				x.addProperty("occ", s.canOcclude());
				x.addProperty("repl", s.canBeReplaced());
				x.addProperty("push", s.getPistonPushReaction().toString());
				x.addProperty("lb", s.getLightDampening());
				x.addProperty("sky", s.propagatesSkylightDown());
				x.addProperty("lava", s.ignitedByLava());
				x.addProperty("tick", s.isRandomlyTicking());
				x.addProperty("air", s.isAir());
				x.addProperty("shape", shape(s.getShape(e, z)));
				x.addProperty("coll", shape(s.getCollisionShape(e, z)));
			}
		}
		for (var item : BuiltInRegistries.ITEM) {
			var id = BuiltInRegistries.ITEM.getKey(item);
			if (!id.getNamespace().equals("edenring")) continue;
			JsonObject o = new JsonObject();
			o.addProperty("class", item.getClass().getSimpleName());
			o.addProperty("stack", item.getDefaultMaxStackSize());
			out.add("item:" + id.getPath(), o);
		}
		return out;
	}
}
