package paulevs.edenring.blocks;
import paulevs.edenring.lib.P;

import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import paulevs.edenring.registries.EdenItems;

import java.util.Collections;
import java.util.List;


public class AstralliumOreBlock extends Block {
    public static BlockBehaviour.Properties PROPERTIES = P.of().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().sound(BlockSoundSets.STONE).strength(30f, 10f).lightLevel(s -> 2).requiresCorrectToolForDrops()
            .pushReaction(PushReaction.IMMOVEABLE);

    public AstralliumOreBlock() {
        super(PROPERTIES);
    }

    @Override
    public int getLightDampening(BlockState state) {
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
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> dropsOriginal = super.getDrops(state, builder);
        if (!dropsOriginal.isEmpty())
            return dropsOriginal;
        return Collections.singletonList(new ItemStack(EdenItems.ASTRALLIUM));
    }

}
