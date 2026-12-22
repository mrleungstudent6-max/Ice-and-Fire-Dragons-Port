package com.github.alexthe666.iceandfire.forge.event.level;

import com.github.alexthe666.iceandfire.forge.eventbus.api.Cancelable;
import com.github.alexthe666.iceandfire.forge.eventbus.api.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final BlockState state;

    public BlockEvent(Level level, BlockPos pos, BlockState state) {
        this.level = level;
        this.pos = pos;
        this.state = state;
    }

    public Level getLevel() {
        return this.level;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public BlockState getState() {
        return this.state;
    }

    @Cancelable
    public static class BreakEvent extends BlockEvent {
        private final Player player;

        public BreakEvent(Level level, BlockPos pos, BlockState state, Player player) {
            super(level, pos, state);
            this.player = player;
        }

        public Player getPlayer() {
            return this.player;
        }
    }
}
