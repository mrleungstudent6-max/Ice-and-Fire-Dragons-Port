package paulevs.edenring.lib;

public final class ColorUtil {
	private ColorUtil() {}

	public static int color(int r, int g, int b) {
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}
}
