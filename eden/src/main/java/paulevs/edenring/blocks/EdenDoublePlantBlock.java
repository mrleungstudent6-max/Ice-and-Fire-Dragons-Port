package paulevs.edenring.blocks;
import paulevs.edenring.lib.Drops;
import net.minecraft.world.item.ItemStack;
import paulevs.edenring.lib.BaseDoublePlantBlock;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;
import paulevs.edenring.EdenRing;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EdenDoublePlantBlock extends BaseDoublePlantBlock {


	
	@Override
	protected boolean isTerrain(BlockState blockState) {
		Block block = blockState.getBlock();
		return block instanceof GrassBlock || block instanceof MossyStoneBlock || blockState.is(BlockTags.DIRT) || blockState.is(Blocks.FARMLAND);
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		ItemStack tool = builder.getParameter(LootContextParams.TOOL);
		if (Drops.shearsOrSilk(tool)) {
			return Lists.newArrayList(new ItemStack(this));
		}
		else {
			return Collections.EMPTY_LIST;
		}
	}
}
