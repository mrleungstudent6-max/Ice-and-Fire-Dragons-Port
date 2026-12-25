package paulevs.edenring.blocks;

import net.minecraft.world.level.material.Material;
import paulevs.edenring.lib.P;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import paulevs.edenring.registries.EdenItems;

import java.util.Collections;
import java.util.List;


public class AstralliumOreBlock extends Block {
    public static BlockBehaviour.Properties PROPERTIES = P.of(Material.STONE).requiresCorrectToolForDrops().sound(SoundType.STONE).strength(30f, 10f).lightLevel(s -> 2).requiresCorrectToolForDrops();

    public AstralliumOreBlock() {
        super(PROPERTIES);
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 15;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState blockstate, BlockGetter blockAccess, BlockPos pos, Direction side) {
        return 3;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        List<ItemStack> dropsOriginal = super.getDrops(state, builder);
        if (!dropsOriginal.isEmpty())
            return dropsOriginal;
        return Collections.singletonList(new ItemStack(EdenItems.ASTRALLIUM));
    }


    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }
}
