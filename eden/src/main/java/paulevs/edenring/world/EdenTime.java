package paulevs.edenring.world;

import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public final class EdenTime {
	private EdenTime() {}

	/** 0 = noon, 0.5 = midnight, with the slower sun at dawn and dusk (Level.getTimeOfDay before the clocks of 26.x) */
	public static float getTimeOfDay(Level level) {
		double day = Mth.frac(level.getOverworldClockTime() / 24000.0 - 0.25);
		double curve = 0.5 - Math.cos(day * Math.PI) / 2.0;
		return (float) (day * 2.0 + curve) / 3.0F;
	}

	public static boolean isNight(Level level) {
		float time = getTimeOfDay(level);
		return time > 0.25F && time < 0.75F;
	}
}
