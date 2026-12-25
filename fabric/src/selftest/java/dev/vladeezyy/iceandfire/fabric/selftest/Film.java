package dev.vladeezyy.iceandfire.fabric.selftest;

import com.github.alexthe666.iceandfire.client.IafKeybindRegistry;
import com.github.alexthe666.iceandfire.client.gui.bestiary.GuiBestiary;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.enums.EnumBestiaryPages;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;

import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Records films of the running game without a graphics card, inert unless {@code iceandfire.film} names a script. While it
 * records, every frame moves the game on by 1/30 s however long it takes to draw, and the server keeps the client's step.
 * One command per line, one after another; "wait N" ticks. See {@link #run}.
 */
public final class Film {
	private static final Logger LOG = LogUtils.getLogger();
	private static final double FRAME = 1000.0 / 30;
	private static List<String> script;
	private static int line, waitUntil, settleUntil;
	private static boolean opened;
	private static volatile boolean recording, stepping;
	private static volatile int clientTicks, serverTicks;
	private static double virtual = -1;
	private static long last;
	private static Process ffmpeg;
	private static WritableByteChannel pipe;
	private static ByteBuffer pixels;
	private static int frames;

	/** The camera: null, or its place at a time in ticks */
	private interface Path3 { double[] at(double time); }
	private static Path3 camera;
	private static int turnStart, turnTicks;
	private static float[] turn;
	private static final List<Consumer<ServerPlayer>> everyTick = new ArrayList<>();

	private static int forgeY;

	private Film() {}

	static void register() {
		String file = System.getProperty("iceandfire.film");
		if (file == null) return;
		try {
			script = Files.readAllLines(Path.of(file));
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
		ClientTickEvents.END_CLIENT_TICK.register(Film::tick);
		ServerTickEvents.START_SERVER_TICK.register(server -> {
			long end = System.currentTimeMillis() + 5000;
			while (stepping && serverTicks > clientTicks && System.currentTimeMillis() < end) sleep();
			serverTicks++;
			if (server.getPlayerList().getPlayerCount() > 0) for (Consumer<ServerPlayer> step : List.copyOf(everyTick)) step.accept(server.getPlayerList().getPlayers().get(0));
		});
	}

	private static void sleep() {
		try {
			Thread.sleep(1);
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
	}

	public static long clock(long time) {
		if (script == null) return time;
		if (virtual < 0) virtual = last = time;
		virtual += recording ? FRAME : time - last;
		last = time;
		if (stepping) {
			long end = System.currentTimeMillis() + 5000;
			while (serverTicks < clientTicks && !Minecraft.getInstance().isPaused() && System.currentTimeMillis() < end) sleep();
		}
		return (long) virtual;
	}

	public static void beforeFrame(Minecraft mc) {
		if (script == null || mc.player == null) return;
		double time = clientTicks + mc.getTimer().getGameTimeDeltaPartialTick(true);
		if (camera != null) {
			double[] c = camera.at(time);
			if (c == null) return;
			place(mc, c);
		} else if (turn != null) {
			double u = ease((time - turnStart) / turnTicks);
			mc.player.setYRot((float) Mth.lerp(u, turn[0], turn[2]));
			mc.player.setXRot((float) Mth.lerp(u, turn[1], turn[3]));
			mc.player.yRotO = mc.player.getYRot();
			mc.player.xRotO = mc.player.getXRot();
			if (u >= 1) turn = null;
		}
	}

	private static void place(Minecraft mc, double[] c) {
		var p = mc.player;
		double y = c[1] - p.getEyeHeight();
		p.setPos(c[0], y, c[2]);
		p.xo = p.xOld = c[0];
		p.yo = p.yOld = y;
		p.zo = p.zOld = c[2];
		p.setDeltaMovement(Vec3.ZERO);
		p.setYRot((float) c[3]);
		p.setXRot((float) c[4]);
		p.yRotO = p.getYRot();
		p.xRotO = p.getXRot();
	}

	public static void afterFrame(Minecraft mc) {
		if (!recording || mc.level == null) return;
		int w = mc.getMainRenderTarget().width, h = mc.getMainRenderTarget().height;
		if (pixels == null) pixels = ByteBuffer.allocateDirect(w * h * 4);
		pixels.clear();
		mc.getMainRenderTarget().bindRead();
		GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
		GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
		mc.getMainRenderTarget().unbindRead();
		try {
			while (pixels.hasRemaining()) pipe.write(pixels);
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
		frames++;
	}

	private static double ease(double u) {
		u = Mth.clamp(u, 0, 1);
		return u * u * (3 - 2 * u);
	}

	private static void tick(Minecraft mc) {
		clientTicks++;
		if (!opened) {
			if (mc.screen instanceof AccessibilityOnboardingScreen) {
				mc.options.onboardAccessibility = false;
				mc.setScreen(new TitleScreen());
			} else if (mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
				opened = true;
				String world = "film";
				if (mc.getLevelSource().levelExists(world)) {
					mc.createWorldOpenFlows().openWorld(world, () -> {});
				} else {
					LevelSettings settings = new LevelSettings(world, GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
					mc.createWorldOpenFlows().createFreshLevel(world, settings, new WorldOptions(Long.parseLong(System.getenv().getOrDefault("FILM_SEED", "2024")), true, false), WorldPresets::createNormalWorldDimensions, new TitleScreen());
				}
			}
			return;
		}
		if (mc.player == null && (mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen || mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen)) {
			// "worlds with experimental settings": go on without a backup
			var buttons = mc.screen.children().stream().filter(b -> b instanceof net.minecraft.client.gui.components.Button).map(b -> (net.minecraft.client.gui.components.Button) b).toList();
			LOG.info("[film] screen {}: {}", mc.screen.getClass().getSimpleName(), buttons.stream().map(b -> b.getMessage().getString()).toList());
			buttons.get(mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen ? 1 : 0).onPress();
			return;
		}
		if (mc.player == null || mc.getSingleplayerServer() == null) return;
		mc.options.pauseOnLostFocus = false;
		mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
		mc.getToasts().clear();
		if (mc.screen instanceof PauseScreen) mc.setScreen(null);
		if (settleUntil > 0) {
			if (clientTicks < settleUntil && !(clientTicks > settleUntil - 360 && mc.levelRenderer.hasRenderedAllSections())) return;
			settleUntil = 0;
		}
		while (line < script.size() && clientTicks >= waitUntil && settleUntil == 0) {
			String text = script.get(line++).strip();
			if (text.isEmpty() || text.startsWith("#")) continue;
			if (!text.startsWith("wait")) LOG.info("[film] {} {}", clientTicks, text);
			try {
				run(mc, text, text.split(" +"));
			} catch (Throwable t) {
				LOG.error("[film] failed: {}", text, t);
			}
		}
		if (line >= script.size()) mc.stop();
	}

	private static void server(Minecraft mc, Consumer<ServerPlayer> step) {
		MinecraftServer server = mc.getSingleplayerServer();
		server.execute(() -> {
			try {
				step.accept(server.getPlayerList().getPlayers().get(0));
			} catch (Throwable t) {
				LOG.error("[film] server step failed", t);
			}
		});
	}

	/** "12.5", or "g3" = 3 blocks above the ground there */
	private static double height(Minecraft mc, String y, double x, double z) {
		if (y.startsWith("F")) return forgeY + (y.length() > 1 ? Double.parseDouble(y.substring(1)) : 1.5);
		if (!y.startsWith("g")) return Double.parseDouble(y);
		// the client has no height map without leaves
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(Mth.floor(x), mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) - 1, Mth.floor(z));
		if (at.getY() < mc.level.getMinBuildHeight()) LOG.warn("[film] no ground at {} {}", x, z);
		while (at.getY() > mc.level.getMinBuildHeight()) {
			var state = mc.level.getBlockState(at);
			if (!state.isAir() && !state.is(net.minecraft.tags.BlockTags.LEAVES) && !state.is(net.minecraft.tags.BlockTags.LOGS) && (state.blocksMotion() || !state.getFluidState().isEmpty())) break;
			at.move(0, -1, 0);
		}
		return at.getY() + 1 + Double.parseDouble(y.substring(1));
	}

	private static double[] spot(Minecraft mc, String[] a, int i) {
		double x = Double.parseDouble(a[i]), z = Double.parseDouble(a[i + 2]);
		return new double[]{x, height(mc, a[i + 1], x, z), z, Double.parseDouble(a[i + 3]), Double.parseDouble(a[i + 4])};
	}

	private static Entity find(Minecraft mc, String type) {
		Entity best = null;
		for (Entity e : mc.level.entitiesForRendering()) {
			if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals(type) && (best == null || e.distanceTo(mc.player) < best.distanceTo(mc.player))) best = e;
		}
		return best;
	}

	private static KeyMapping key(Minecraft mc, String name) {
		return switch (name) {
			case "jump" -> mc.options.keyJump;
			case "forward" -> mc.options.keyUp;
			case "shift" -> mc.options.keyShift;
			case "use" -> mc.options.keyUse;
			case "attack" -> mc.options.keyAttack;
			case "down" -> IafKeybindRegistry.dragon_down;
			case "fire" -> IafKeybindRegistry.dragon_fireAttack;
			case "strike" -> IafKeybindRegistry.dragon_strike;
			default -> throw new IllegalArgumentException(name);
		};
	}

	private static void run(Minecraft mc, String text, String[] a) throws Exception {
		switch (a[0]) {
			case "wait" -> waitUntil = clientTicks + Integer.parseInt(a[1]);
			// until the chunks in sight are drawn
			case "settle" -> settleUntil = clientTicks + 400;
			case "s" -> server(mc, p -> {
				MinecraftServer server = p.getServer();
				server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSource(server), text.substring(2));
			});
			// sg X Y Z COMMAND: "{}" in it becomes the place, Y may be gN
			case "sg" -> {
				double x = Double.parseDouble(a[1]), z = Double.parseDouble(a[3]), y = height(mc, a[2], x, z);
				String command = String.join(" ", java.util.Arrays.copyOfRange(a, 4, a.length)).replace("{}", x + " " + y + " " + z).replace("[]", Mth.floor(x) + " " + Mth.floor(y) + " " + Mth.floor(z));
				server(mc, p -> p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSource(p.getServer()), command));
			}
			// roost X Z: a fire dragon roost, without the random chance of world generation
			case "roost" -> {
				double x = Double.parseDouble(a[1]), z = Double.parseDouble(a[2]), y = height(mc, "g0", x, z);
				server(mc, p -> {
					var old = com.github.alexthe666.iceandfire.IafConfig.generateDragonRoostChance;
					com.github.alexthe666.iceandfire.IafConfig.generateDragonRoostChance = 1;
					p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "place feature iceandfire:fire_dragon_roost " + Mth.floor(x) + " " + Mth.floor(y) + " " + Mth.floor(z));
					com.github.alexthe666.iceandfire.IafConfig.generateDragonRoostChance = old;
				});
			}
			// scan BLOCK: the chunks around with the most of this block
			case "scan" -> {
				var found = new java.util.ArrayList<int[]>();
				for (int cx = -11; cx <= 11; cx++) for (int cz = -11; cz <= 11; cz++) {
					var chunk = mc.level.getChunk(mc.player.chunkPosition().x + cx, mc.player.chunkPosition().z + cz);
					int[] sum = {0, 0, 0, 0};
					for (var section : chunk.getSections()) if (section.maybeHas(st -> st.is(net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(a[1]))))) {
						int base = mc.level.getSectionYFromSectionIndex(java.util.Arrays.asList(chunk.getSections()).indexOf(section)) * 16;
						for (int i = 0; i < 4096; i++) if (section.getBlockState(i & 15, i >> 8, i >> 4 & 15).is(net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(a[1])))) {
							sum[0]++; sum[1] += chunk.getPos().getMinBlockX() + (i & 15); sum[2] += base + (i >> 8); sum[3] += chunk.getPos().getMinBlockZ() + (i >> 4 & 15);
						}
					}
					if (sum[0] > 0) found.add(sum);
				}
				found.sort((l, r) -> r[0] - l[0]);
				for (int i = 0; i < Math.min(6, found.size()); i++) LOG.info("[film] scan {} {}: {} {} {}", a[1], found.get(i)[0], found.get(i)[1] / found.get(i)[0], found.get(i)[2] / found.get(i)[0], found.get(i)[3] / found.get(i)[0]);
			}
			case "hud" -> mc.options.hideGui = !a[1].equals("on");
			case "fov" -> mc.options.fov().set(Integer.parseInt(a[1]));
			case "view" -> mc.options.setCameraType(CameraType.values()[Integer.parseInt(a[1])]);
			case "cam" -> {
				double[] at = spot(mc, a, 1);
				camera = time -> at;
			}
			// move TICKS from x y z yaw pitch to x y z yaw pitch
			case "move" -> {
				int ticks = Integer.parseInt(a[1]), start = clientTicks;
				double[] from = spot(mc, a, 2), to = spot(mc, a, 7);
				boolean linear = a.length > 12;
				camera = time -> {
					double u = linear ? Mth.clamp((time - start) / ticks, 0, 1) : ease((time - start) / ticks);
					double[] at = new double[5];
					for (int i = 0; i < 5; i++) at[i] = Mth.lerp(u, from[i], to[i]);
					return at;
				};
			}
			// orbit TICKS type distance height yawFrom yawTo [aim]: around the nearest one, which may move
			case "orbit" -> {
				int ticks = Integer.parseInt(a[1]), start = clientTicks;
				Entity e = find(mc, a[2]);
				if (e == null) throw new IllegalStateException("no " + a[2]);
				double dist = Double.parseDouble(a[3]), up = Double.parseDouble(a[4]), y0 = Double.parseDouble(a[5]), y1 = Double.parseDouble(a[6]);
				double aim = a.length > 7 ? Double.parseDouble(a[7]) : e.getBbHeight() / 2;
				double[] smooth = new double[4];
				camera = time -> {
					float partial = (float) (time - clientTicks);
					Vec3 p = e.getPosition(partial);
					// follows softly: no jerks with the animal's steps
					double k = smooth[3] == 0 ? 1 : 0.12;
					smooth[3] = 1;
					smooth[0] += (p.x - smooth[0]) * k;
					smooth[1] += (p.y - smooth[1]) * k;
					smooth[2] += (p.z - smooth[2]) * k;
					double yaw = Math.toRadians(Mth.lerp(Mth.clamp((time - start) / ticks, 0, 1), y0, y1));
					double cx = smooth[0] - Math.sin(yaw) * dist, cz = smooth[2] + Math.cos(yaw) * dist, cy = smooth[1] + up;
					double ty = smooth[1] + aim;
					int ground = mc.level.getHeight(Heightmap.Types.WORLD_SURFACE, Mth.floor(cx), Mth.floor(cz));
					if (a.length > 8) cy = Math.max(cy, ground + 0.7);
					double dx = smooth[0] - cx, dz = smooth[2] - cz, dy = ty - cy;
					return new double[]{cx, cy, cz, Math.toDegrees(Math.atan2(-dx, dz)), Math.toDegrees(-Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)))};
				};
			}
			case "free" -> camera = null;
			// turn TICKS yaw pitch: the player looks there
			case "turn" -> {
				turnStart = clientTicks;
				turnTicks = Integer.parseInt(a[1]);
				turn = new float[]{mc.player.getYRot(), mc.player.getXRot(), Float.parseFloat(a[2]), Float.parseFloat(a[3])};
				camera = null;
			}
			case "key" -> KeyMapping.set(InputConstants.getKey(key(mc, a[1]).saveString()), a[2].equals("1"));
			case "click" -> KeyMapping.click(InputConstants.getKey(key(mc, a[1]).saveString()));
			// dragon fire|ice|lightning x y z yaw days variant [tame] [sit] [sleep] [fly] [noai]
			case "dragon" -> {
				double x = Double.parseDouble(a[2]), z = Double.parseDouble(a[4]), y = height(mc, a[3], x, z);
				List<String> flags = List.of(a);
				server(mc, p -> {
					ServerLevel level = p.serverLevel();
					EntityDragonBase d = (EntityDragonBase) (a[1].equals("fire") ? IafEntityRegistry.FIRE_DRAGON : a[1].equals("ice") ? IafEntityRegistry.ICE_DRAGON : IafEntityRegistry.LIGHTNING_DRAGON).get().create(level);
					float yaw = Float.parseFloat(a[5]);
					d.moveTo(x, y, z, yaw, 0);
					d.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(x, y, z)), MobSpawnType.COMMAND, null);
					d.setAgeInDays(Integer.parseInt(a[6]));
					d.setVariant(Integer.parseInt(a[7]));
					d.setYRot(yaw);
					d.setYBodyRot(yaw);
					d.setYHeadRot(yaw);
					d.setHunger(100);
					d.setHealth(d.getMaxHealth());
					d.setPersistenceRequired();
					d.addTag("film");
					d.addTag(a[1]);
					if (flags.contains("tame")) d.tame(p);
					if (flags.contains("sit")) {
						d.setCommand(1);
						d.setInSittingPose(true);
					}
					if (flags.contains("stay")) d.setCommand(1);
					if (flags.contains("sleep")) d.setInSittingPose(false);
					if (flags.contains("fly")) d.setFlying(true);
					if (flags.contains("noai")) d.setNoAi(true);
					level.addFreshEntity(d);
				});
			}
			// breath TAG TICKS x y z: the dragon's breath at a place, as at a dragon forge
			case "breath" -> {
				double x = Double.parseDouble(a[3]), z = Double.parseDouble(a[5]), y = height(mc, a[4], x, z);
				int[] left = {Integer.parseInt(a[2])};
				everyTick.add(new Consumer<>() {
					@Override
					public void accept(ServerPlayer p) {
						for (EntityDragonBase d : p.serverLevel().getEntitiesOfClass(EntityDragonBase.class, p.getBoundingBox().inflate(300), e -> e.getTags().contains(a[1]))) {
							d.setBreathingFire(left[0] > 0);
							d.getLookControl().setLookAt(x, y, z, 30, 30);
							if (left[0] > 0 && d.isActuallyBreathingFire()) d.stimulateFire(x, y, z, 1);
						}
						if (left[0]-- <= 0) everyTick.remove(this);
					}
				});
			}
			// darmor TAG MATERIAL: the four parts of a dragon armor
			case "darmor" -> server(mc, p -> {
				for (EntityDragonBase d : p.serverLevel().getEntitiesOfClass(EntityDragonBase.class, p.getBoundingBox().inflate(300), e -> e.getTags().contains(a[1]))) {
					String[] parts = {"head", "neck", "body", "tail"};
					for (int i = 0; i < 4; i++) {
						var id = net.minecraft.resources.ResourceLocation.parse("iceandfire:dragonarmor_" + a[2] + "_" + parts[i]);
						if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id)) LOG.error("[film] no item {}", id);
						d.dragonInventory.setItem(i + 1, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id)));
					}
				}
			});
			// forge X Z dx,dy,dz,block;...: blocks on the ground of this column
			case "forge", "forge0" -> {
				int x = Integer.parseInt(a[1]), z = Integer.parseInt(a[2]);
				if (a[0].equals("forge")) forgeY = Mth.floor(height(mc, "g0", x, z));
				server(mc, p -> {
					for (String b : a[3].split(";")) {
						String[] c = b.split(",", 4);
						p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSource(p.getServer()),
							"setblock " + (x + Integer.parseInt(c[0])) + " " + (forgeY + Integer.parseInt(c[1])) + " " + (z + Integer.parseInt(c[2])) + " " + c[3]);
					}
				});
			}
			case "stand" -> {
				double x = Double.parseDouble(a[1]), z = Double.parseDouble(a[3]), y = height(mc, a[2], x, z);
				server(mc, p -> p.connection.teleport(x, y, z, Float.parseFloat(a[4]), Float.parseFloat(a[5])));
				camera = null;
			}
			case "gui" -> {
				switch (a[1]) {
					case "bestiary" -> {
						ItemStack book = new ItemStack(IafItemRegistry.BESTIARY.get());
						for (EnumBestiaryPages page : EnumBestiaryPages.values()) EnumBestiaryPages.addPage(page, book);
						GuiBestiary gui = new GuiBestiary(book);
						mc.setScreen(gui);
						if (a.length > 2) {
							gui.pageType = EnumBestiaryPages.valueOf(a[2]);
							gui.bookPages = Integer.parseInt(a[3]);
							var index = GuiBestiary.class.getDeclaredField("index");
							index.setAccessible(true);
							index.setBoolean(gui, false);
						}
					}
					case "eden" -> {
						var field = paulevs.edenring.gui.GuideBookScreen.class.getDeclaredField("pageIndex");
						field.setAccessible(true);
						field.setInt(null, Integer.parseInt(a[2]));
						mc.setScreen(new paulevs.edenring.gui.GuideBookScreen());
					}
					case "dragon" -> server(mc, p -> p.serverLevel().getEntitiesOfClass(EntityDragonBase.class, p.getBoundingBox().inflate(20)).stream().findFirst().ifPresent(d -> d.openInventory(p)));
					default -> mc.setScreen(null);
				}
			}
			case "rec" -> {
				int w = mc.getMainRenderTarget().width, h = mc.getMainRenderTarget().height;
				String out = System.getenv("FILM_OUT") + "/" + a[1] + ".mkv";
				ffmpeg = new ProcessBuilder("ffmpeg", "-loglevel", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgba", "-s", w + "x" + h, "-r", "30", "-i", "-",
					"-vf", "vflip", "-c:v", "libx264", "-preset", "ultrafast", "-crf", "12", "-pix_fmt", "yuv420p", out).redirectError(ProcessBuilder.Redirect.INHERIT).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
				OutputStream stdin = ffmpeg.getOutputStream();
				pipe = Channels.newChannel(stdin);
				frames = 0;
				serverTicks = clientTicks;
				recording = stepping = true;
			}
			case "stop" -> {
				recording = stepping = false;
				pipe.close();
				LOG.info("[film] frames {} ffmpeg {}", frames, ffmpeg.waitFor());
			}
			case "shot" -> Screenshot.grab(mc.gameDirectory, a[1] + ".png", mc.getMainRenderTarget(), message -> {});
			case "say" -> LOG.info("[film] at {} {} {} in {}", mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("?"));
			case "end" -> line = script.size();
			default -> LOG.error("[film] unknown {}", text);
		}
	}
}
