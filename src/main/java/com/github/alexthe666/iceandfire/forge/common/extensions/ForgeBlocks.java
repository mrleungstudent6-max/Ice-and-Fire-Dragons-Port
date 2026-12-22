package com.github.alexthe666.iceandfire.forge.common.extensions;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.StemGrownBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import org.jetbrains.annotations.Nullable;

/** The answers of Forge's block extensions that the mod asks for */
public final class ForgeBlocks {
    private ForgeBlocks() {
    }

    public static boolean isLadder(BlockState state) {
        return state.is(BlockTags.CLIMBABLE);
    }

    public static boolean isBurning(BlockState state) {
        return state.is(Blocks.FIRE) || state.is(Blocks.LAVA);
    }

    @Nullable
    public static BlockPathTypes getBlockPathType(BlockState state) {
        return state.is(Blocks.LAVA) ? BlockPathTypes.LAVA : isBurning(state) ? BlockPathTypes.DAMAGE_FIRE : null;
    }

    /** The blocks that are an IPlantable in Forge */
    public static boolean isPlantable(BlockState state) {
        Block block = state.getBlock();
        return block instanceof BushBlock || block instanceof StemGrownBlock || block instanceof SugarCaneBlock || block instanceof CactusBlock || block instanceof BambooStalkBlock;
    }
}
