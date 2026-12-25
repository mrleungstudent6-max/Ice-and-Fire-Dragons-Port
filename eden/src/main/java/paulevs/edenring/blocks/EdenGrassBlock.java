package paulevs.edenring.blocks;
import net.minecraft.world.item.ItemInstance;
import paulevs.edenring.lib.Drops;
import paulevs.edenring.lib.P;
import net.minecraft.world.level.block.BonemealSource;

import com.google.common.collect.Maps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import paulevs.edenring.registries.EdenBiomes;
import paulevs.edenring.registries.EdenBlocks;


import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EdenGrassBlock extends GrassBlock {
	public EdenGrassBlock() {
		super(P.copy(Blocks.GRASS_BLOCK));
	}
	
	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		ItemInstance tool = builder.getParameter(LootContextParams.TOOL);
		if (!Drops.silk(tool)) {
			return Collections.singletonList(new ItemStack(Blocks.DIRT));
		}
		return Collections.singletonList(new ItemStack(this));
	}
	
	
	
	
	
	

    @Override
    public void performBonemeal(ServerLevel serverLevel, RandomSource randomSource, BlockPos blockPos, BlockState blockState, BonemealSource source) {
        super.performBonemeal(serverLevel, randomSource, blockPos, blockState, source);
		if (isValidBonemealTarget(serverLevel, blockPos, blockState, source)) {
			for (Direction direction : Direction.values()) {
				Boolean spread = false;
				BlockPos nearby = blockPos.relative(direction);
				spread = serverLevel.getBlockState(nearby).is(EdenBlocks.EDEN_GRASS_BLOCK) && serverLevel.getBlockState(nearby.above()).isAir();
				if (spread) {
					if (serverLevel.getBiome(nearby).is(EdenBiomes.GOLDEN_FOREST)) {
						serverLevel.setBlock(nearby.above(), EdenBlocks.GOLDEN_GRASS.defaultBlockState(), 2);
					}
					break;
				}
			}
		}
    }
}
