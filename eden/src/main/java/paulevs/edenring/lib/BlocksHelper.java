package paulevs.edenring.lib;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/** From BCLib (MIT), without what is not used here */
public class BlocksHelper {
	private static final int SET_SILENT = Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS;
	private static final int SET_OBSERV = Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS;
	private static final Set<ResourceKey<BlockSoundSet>> PLANT_SOUNDS = Set.of(BlockSoundSets.GRASS, BlockSoundSets.WET_GRASS, BlockSoundSets.CROP, BlockSoundSets.CAVE_VINES);
	public static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
	public static final Direction[] DIRECTIONS = Direction.values();

	public static void setWithoutUpdate(LevelAccessor world, BlockPos pos, BlockState state) {
		world.setBlock(pos, state, SET_SILENT);
	}

	public static void setWithoutUpdate(LevelAccessor world, BlockPos pos, Block block) {
		world.setBlock(pos, block.defaultBlockState(), SET_SILENT);
	}

	public static void setWithUpdate(LevelAccessor world, BlockPos pos, BlockState state) {
		world.setBlock(pos, state, SET_OBSERV);
	}

	public static void setWithUpdate(LevelAccessor world, BlockPos pos, Block block) {
		world.setBlock(pos, block.defaultBlockState(), SET_OBSERV);
	}

	public static int upRay(LevelAccessor world, BlockPos pos, int maxDist) {
		int length = 0;
		for (int j = 1; j < maxDist && world.isEmptyBlock(pos.above(j)); j++) length++;
		return length;
	}

	public static int downRay(LevelAccessor world, BlockPos pos, int maxDist) {
		int length = 0;
		for (int j = 1; j < maxDist && world.isEmptyBlock(pos.below(j)); j++) length++;
		return length;
	}

	public static Direction randomHorizontal(RandomSource random) {
		return HORIZONTAL[random.nextInt(4)];
	}

	public static Direction randomDirection(RandomSource random) {
		return DIRECTIONS[random.nextInt(6)];
	}

	public static boolean replaceableOrPlant(BlockState state) {
		Block block = state.getBlock();
		return state.canBeReplaced() || block instanceof VegetationBlock || block instanceof BushBlock || block instanceof BasePlantBlock
			|| block instanceof BaseDoublePlantBlock || block instanceof BaseVineBlock
			|| state.getSounds().filter(PLANT_SOUNDS::contains).isPresent();
	}
}
