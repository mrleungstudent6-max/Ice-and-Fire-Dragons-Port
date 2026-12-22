package com.github.alexthe666.iceandfire.forge.common;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.function.Supplier;

/** A spawn egg that dispensers use too: vanilla gives its own eggs that behaviour before mods are loaded. */
public class ForgeSpawnEggItem extends SpawnEggItem {
    private static final DefaultDispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        public ItemStack execute(BlockSource source, ItemStack stack) {
            Direction face = source.getBlockState().getValue(DispenserBlock.FACING);
            EntityType<?> type = ((SpawnEggItem) stack.getItem()).getType(stack.getTag());
            try {
                type.spawn(source.getLevel(), stack, null, source.getPos().relative(face), MobSpawnType.DISPENSER, face != Direction.UP, false);
            } catch (Exception e) {
                LOGGER.error("Error while dispensing spawn egg from dispenser at {}", source.getPos(), e);
                return ItemStack.EMPTY;
            }
            stack.shrink(1);
            source.getLevel().gameEvent(null, GameEvent.ENTITY_PLACE, source.getPos());
            return stack;
        }
    };
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    public ForgeSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties properties) {
        super(type.get(), backgroundColor, highlightColor, properties);
        DispenserBlock.registerBehavior(this, DISPENSE);
    }
}
