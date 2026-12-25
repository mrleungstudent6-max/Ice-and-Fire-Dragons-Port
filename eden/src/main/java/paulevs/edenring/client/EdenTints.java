package paulevs.edenring.client;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.GrassColor;
import paulevs.edenring.blocks.VolvoxBlock;

import java.awt.Color;

final class EdenTints {
	static final BlockColor GRASS = (state, level, pos, tint) -> {
		if (level == null || pos == null) return GrassColor.get(0.5F, 1.0F);
		return BiomeColors.getAverageGrassColor(level, pos);
	};

	/** The grass colour with a slightly different hue */
	static final BlockColor MOSS = (state, level, pos, tint) -> {
		if (level == null || pos == null) return GrassColor.get(0.5F, 1.0F);
		int color = BiomeColors.getAverageGrassColor(level, pos);
		float[] hsb = Color.RGBtoHSB(color >> 16 & 255, color >> 8 & 255, color & 255, null);
		return Color.HSBtoRGB(hsb[0] + 0.02F, hsb[1], hsb[2]);
	};

	static final BlockColor VOLVOX = (state, level, pos, tint) -> {
		if (level == null || pos == null) return VolvoxBlock.getColor(null);
		return VolvoxBlock.getColor(pos);
	};

	private EdenTints() {}
}
