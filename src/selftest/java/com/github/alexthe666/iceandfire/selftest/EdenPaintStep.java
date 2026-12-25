package com.github.alexthe666.iceandfire.selftest;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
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
		int server = mc.getSingleplayerServer().getLevel(mc.level.dimension()).getEntitiesOfClass(EdenPainting.class, box).size();
		int client = mc.level.getEntitiesOfClass(EdenPainting.class, box).size();
		LogUtils.getLogger().info("[eden] PAINTINGS {}: hung {}, server {}, client {}", hung > 1 && hung == server && hung == client ? "OK" : "FAIL", hung, server, client);
	}
}
