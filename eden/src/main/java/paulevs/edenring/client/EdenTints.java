package paulevs.edenring.client;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.state.BlockState;
import paulevs.edenring.blocks.VolvoxBlock;

import java.awt.Color;

final class EdenTints {
	static final BlockTintSource GRASS = new BlockTintSource() {
		@Override
		public int color(BlockState state) {
			return GrassColor.get(0.5F, 1.0F);
		}

		@Override
		public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			return BiomeColors.getAverageGrassColor(level, pos);
		}
	};

	/** The grass colour with a slightly different hue */
	static final BlockTintSource MOSS = new BlockTintSource() {
		@Override
		public int color(BlockState state) {
			return GrassColor.get(0.5F, 1.0F);
		}

		@Override
		public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			int color = BiomeColors.getAverageGrassColor(level, pos);
			float[] hsb = Color.RGBtoHSB(color >> 16 & 255, color >> 8 & 255, color & 255, null);
			return Color.HSBtoRGB(hsb[0] + 0.02F, hsb[1], hsb[2]);
		}
	};

	static final BlockTintSource VOLVOX = new BlockTintSource() {
		@Override
		public int color(BlockState state) {
			return VolvoxBlock.getColor(null);
		}

		@Override
		public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			return VolvoxBlock.getColor(pos);
		}
	};

	private EdenTints() {}
}
