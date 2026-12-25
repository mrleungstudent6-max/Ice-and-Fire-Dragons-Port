package com.github.alexthe666.iceandfire.selftest;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import paulevs.edenring.entities.EdenPainting;
import paulevs.edenring.paintings.EdenPaintings;
import paulevs.edenring.paintings.PaintingInfo;

/** Limphium paintings on a wall for {@link EdenScene}: they cannot be summoned by a command, as in the original */
final class EdenPaintStep {
	private static int hung;

	static void hang(Minecraft mc, String arguments) {
		String[] at = arguments.split(" ");
		BlockPos start = new BlockPos(Integer.parseInt(at[0]), Integer.parseInt(at[1]), Integer.parseInt(at[2]));
		var server = mc.getSingleplayerServer();
		var dimension = mc.level.dimension();
		server.execute(() -> {
			var level = server.getLevel(dimension);
			int i = 0;
			for (PaintingInfo info : EdenPaintings.getPaintings()) {
				EdenPainting painting = new EdenPainting(level, start.offset(i++ * 3, 0, 0), Direction.SOUTH);
				painting.setPainting(info);
				boolean fits = painting.survives();
				if (fits && level.addFreshEntity(painting)) hung++;
				LogUtils.getLogger().info("[eden] painting {} {}x{} fits {}", info.getId(), info.getWidth(), info.getHeight(), fits);
			}
			// a wall for each side, high above: the client has to see them on the same wall at the same place
			int up = 12;
			for (Direction side : Direction.Plane.HORIZONTAL) {
				BlockPos wall = start.above(up);
				up += 8;
				for (int along = -1; along < 32; along++) {
					for (int high = -2; high < 4; high++) level.setBlockAndUpdate(wall.relative(side.getClockWise(), along).above(high), Blocks.STONE.defaultBlockState());
				}
				i = 0;
				for (PaintingInfo info : EdenPaintings.getPaintings()) {
					EdenPainting painting = new EdenPainting(level, wall.relative(side.getClockWise(), i++ * 3).relative(side), side);
					painting.setPainting(info);
					if (painting.survives() && level.addFreshEntity(painting)) hung++;
					else LogUtils.getLogger().info("[eden] painting {} fits false on the {} side", info.getId(), side);
				}
			}
			// the item, as a player uses it on the wall
			var player = server.getPlayerList().getPlayers().get(0);
			int count = player.getMainHandItem().getCount();
			BlockPos wall = start.offset(14, -3, -1);
			var result = player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(wall).add(0, 0, 0.5), Direction.SOUTH, wall, false)));
			hung++;
			LogUtils.getLogger().info("[eden] painting by the item: {}, {} -> {} in the hand", result, count, player.getMainHandItem().getCount());
		});
	}

	static void check(Minecraft mc) {
		AABB box = mc.player.getBoundingBox().inflate(64);
		var paintings = mc.getSingleplayerServer().getLevel(mc.level.dimension()).getEntitiesOfClass(EdenPainting.class, box);
		int server = paintings.size();
		int client = 0;
		for (EdenPainting painting : paintings) {
			if (!(mc.level.getEntity(painting.getId()) instanceof EdenPainting seen)) {
				LogUtils.getLogger().info("[eden] painting {} {} is not on the client", painting.getPainting().getId(), painting.getDirection());
			} else if (seen.getPainting() != painting.getPainting() || seen.getDirection() != painting.getDirection() || seen.getBoundingBox().getCenter().distanceTo(painting.getBoundingBox().getCenter()) > 0.01
				|| Math.abs(seen.getBoundingBox().getSize() - painting.getBoundingBox().getSize()) > 0.01) {
				LogUtils.getLogger().info("[eden] painting {} differs: server {} {}, client {} {}", painting.getPainting().getId(), painting.getDirection(), painting.getBoundingBox(), seen.getDirection(), seen.getBoundingBox());
			} else {
				client++;
			}
		}
		LogUtils.getLogger().info("[eden] PAINTINGS {}: hung {}, server {}, client {}", hung > 1 && hung == server && hung == client ? "OK" : "FAIL", hung, server, client);
	}
}
