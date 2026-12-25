package paulevs.edenring.blocks;
import net.minecraft.world.item.ItemInstance;
import paulevs.edenring.lib.Drops;
import paulevs.edenring.lib.BaseDoublePlantBlock;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OverlayDoublePlantBlock extends BaseDoublePlantBlock {
	
	
	
	
	@Override
	protected boolean isTerrain(BlockState blockState) {
		Block block = blockState.getBlock();
		return block instanceof GrassBlock || block instanceof MossyStoneBlock || blockState.is(BlockTags.DIRT) || blockState.is(Blocks.FARMLAND);
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		ItemInstance tool = builder.getParameter(LootContextParams.TOOL);
		if (Drops.shearsOrSilk(tool)) {
			return Lists.newArrayList(new ItemStack(this));
		}
		else {
			return Collections.EMPTY_LIST;
		}
	}
}
