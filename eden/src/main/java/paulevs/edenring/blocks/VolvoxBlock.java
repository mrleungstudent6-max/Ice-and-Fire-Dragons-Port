package paulevs.edenring.blocks;
import net.minecraft.core.BlockPos;
import paulevs.edenring.lib.P;
import paulevs.edenring.lib.ColorUtil;
import paulevs.edenring.lib.OpenSimplexNoise;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;


import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class VolvoxBlock extends SlimeBlock {
	private static final OpenSimplexNoise NOISE = new OpenSimplexNoise("volvox".hashCode());
	
	private static final int[] COLORS;
	
	public VolvoxBlock() {
		super(P.copy(Blocks.SLIME_BLOCK).destroyTime(0.5F));
	}
	
	
	
	
	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return Collections.singletonList(new ItemStack(this));
	}
	
	
	
	/** @param pos null for the item */
	public static int getColor(BlockPos pos) {
		if (pos == null) return COLORS[0];
		float noise = (float) NOISE.eval(pos.getX() * 0.3, pos.getY() * 0.3, pos.getZ() * 0.3);
		return COLORS[Mth.clamp(Mth.floor((noise * 0.5F + 0.5F) * 3.5F + 0.25F), 0, 3)];
	}

	static {
		COLORS = new int[4];
		for (int i = 0; i < 4; i++) {
			float delta = i / 3F;
			int r = Mth.floor(Mth.lerp(delta, 1.0F, 0.5F) * 255);
			int g = Mth.floor(Mth.lerp(delta, 1.0F, 0.6F) * 255);
			COLORS[i] = ColorUtil.color(r, g, 255);
		}
	}
}
