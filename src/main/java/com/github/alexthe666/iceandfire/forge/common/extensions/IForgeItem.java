package com.github.alexthe666.iceandfire.forge.common.extensions;

import com.github.alexthe666.iceandfire.forge.client.extensions.common.IClientItemExtensions;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * The item hooks only Forge has, for the mod's own items (vanilla's Item does not get them, so that nothing clashes with
 * other mods). Mixins of this mod call them where Forge calls its own.
 */
public interface IForgeItem extends FabricItem {
    @Override
    default boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return this.shouldCauseReequipAnimation(oldStack, newStack, false);
    }

    default void onArmorTick(ItemStack stack, Level level, Player player) {
    }

    @Nullable
    default String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, @Nullable String type) {
        return null;
    }

    default void initializeClient(Consumer<IClientItemExtensions> consumer) {
    }

    default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !oldStack.equals(newStack);
    }

    /** @return true to stop the attack */
    default boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return false;
    }

    default boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return enchantment.category.canEnchant(stack.getItem());
    }

    /** @return -1 for the item's own durability */
    default int getMaxDamage(ItemStack stack) {
        return -1;
    }

    default boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return stack.getItem() instanceof net.minecraft.world.item.AxeItem;
    }
}
