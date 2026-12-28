package com.github.alexthe666.iceandfire.selftest;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Client scene of the Eden Ring, inert unless {@code iceandfire.edenscene} names a script: lines "TICK cmd COMMAND" (as the
 * player), "TICK shot NAME", "TICK gui book|none", "TICK hud on|off", "TICK paint X Y Z" (a limphium painting of each kind on the wall behind, and one by the item), "TICK paintcheck", "TICK end". The original mod runs the same scripts.
 */
public final class EdenScene {
	private static final Logger LOG = LogUtils.getLogger();
	private static final String WORLD = "eden_scene";
	private static List<String> script;
	private static boolean opened;
	/** The script waits for the server */
	private static volatile boolean checking;
	private static int tick;

	static void init() {
		String file = System.getProperty("iceandfire.edenscene");
		if (file == null) return;
		try {
			script = Files.readAllLines(Path.of(file));
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
		ForgeTests.clientTick(() -> onTick(Minecraft.getInstance()));
	}

	private static void onTick(Minecraft mc) {
		if (!opened) {
			if (mc.screen instanceof AccessibilityOnboardingScreen) {
				mc.options.onboardAccessibility = false;
				mc.setScreen(new TitleScreen());
			} else if (mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
				opened = true;
				LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.NORMAL, true, new net.minecraft.world.level.GameRules(), WorldDataConfiguration.DEFAULT);
				mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(5L, false, false), WorldPresets::createNormalWorldDimensions);
			}
			return;
		}
		if (mc.player == null || mc.getSingleplayerServer() == null) return;
		mc.options.pauseOnLostFocus = false;
		mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
		mc.getToasts().clear();
		if (mc.screen instanceof PauseScreen) mc.setScreen(null);
		if (checking) return;
		if (tick++ == 5) EdenDump.write();
		for (String line : script) {
			String[] parts = line.split(" ", 3);
			if (parts.length < 2 || line.startsWith("#") || Integer.parseInt(parts[0]) != tick) continue;
			LOG.info("[eden] {}", line);
			try {
				switch (parts[1]) {
					case "cmd" -> mc.player.connection.sendCommand(parts[2]);
					case "shot" -> Screenshot.grab(mc.gameDirectory, "eden_" + parts[2] + ".png", mc.getMainRenderTarget(), message -> {});
					case "gui" -> mc.setScreen(parts[2].equals("book") ? new paulevs.edenring.gui.GuideBookScreen() : null);
					case "hud" -> {
						mc.options.hideGui = !parts[2].equals("on");
					}
					case "use" -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
					case "useblock" -> {
						LOG.info("[eden] hit {} {} holding {} at {}", mc.hitResult.getType(), mc.hitResult.getLocation(), mc.player.getMainHandItem(), mc.player.position());
						net.minecraft.core.BlockPos center = ((net.minecraft.world.phys.BlockHitResult) mc.hitResult).getBlockPos().above();
						var server = mc.getSingleplayerServer().getLevel(mc.level.dimension());
						LOG.info("[eden] frame of {}: client {}, server {}", center, paulevs.edenring.world.EdenPortal.checkNewPortal(mc.level, center), paulevs.edenring.world.EdenPortal.checkNewPortal(server, center));
						for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 1, 2))) LOG.info("[eden] {} {} {}", pos.subtract(center), mc.level.getBlockState(pos), server.getBlockState(pos));
						LOG.info("[eden] result {}", mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, (net.minecraft.world.phys.BlockHitResult) mc.hitResult));
					}
					case "page" -> {
						var field = paulevs.edenring.gui.GuideBookScreen.class.getDeclaredField("pageIndex");
						field.setAccessible(true);
						field.setInt(null, Integer.parseInt(parts[2]));
					}
					case "paint" -> EdenPaintStep.hang(mc, parts[2]);
					case "paintcheck" -> EdenPaintStep.check(mc);
					case "where" -> LOG.info("[eden] {} at {}", mc.level.dimension().location(), mc.player.position());
					case "check" -> {
						var player = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
						checking = true;
						mc.getSingleplayerServer().submit(() -> {
							try {
								EdenCheck.write(player);
								LOG.info("[eden] check written");
							} catch (Throwable t) {
								LOG.error("[eden] check failed", t);
							}
							checking = false;
						});
					}
					// tobiome ID HEIGHT: this version has no /fillbiome
					case "tobiome" -> {
						String id = parts[2].split(" ")[0];
						double height = Double.parseDouble(parts[2].split(" ")[1]);
						var player = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
						mc.getSingleplayerServer().execute(() -> {
							var level = player.serverLevel();
							var found = level.findClosestBiome3d(b -> b.is(new net.minecraft.resources.ResourceLocation(id)), new net.minecraft.core.BlockPos(0, 128, 0), 6400, 32, 64);
							LOG.info("[eden] {} at {}", id, found);
							if (found != null) player.teleportTo(level, found.getFirst().getX(), height, found.getFirst().getZ(), 180, 5);
						});
					}
					case "end" -> mc.stop();
					default -> LOG.error("[eden] unknown {}", line);
				}
			} catch (Throwable t) {
				LOG.error("[eden] step failed: {}", line, t);
			}
		}
	}
}
