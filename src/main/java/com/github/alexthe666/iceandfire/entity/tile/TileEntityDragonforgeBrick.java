package com.github.alexthe666.iceandfire.entity.tile;

import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class TileEntityDragonforgeBrick extends BlockEntity {

    public TileEntityDragonforgeBrick(BlockPos pos, BlockState state) {
        super(IafTileEntityRegistry.DRAGONFORGE_BRICK.get(), pos, state);
    }

    /** Exposed through {@link IafTileEntityRegistry#registerCapabilities} */
    public @Nullable IItemHandler getItemHandler(@Nullable Direction facing) {
        TileEntityDragonforge core = getConnectedTileEntity();
        return core != null ? core.getItemHandler(facing) : null;
    }

    private TileEntityDragonforge getConnectedTileEntity() {
        for (Direction facing : Direction.values()) {
            if (level.getBlockEntity(worldPosition.relative(facing)) instanceof TileEntityDragonforge forge) {
                return forge;
            }
        }
        return null;
    }

}
