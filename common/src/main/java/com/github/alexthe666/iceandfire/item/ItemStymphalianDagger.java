package com.github.alexthe666.iceandfire.item;
import dev.vladeezyy.rampart.server.item.CustomToolMaterial;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

public class ItemStymphalianDagger extends net.minecraft.world.item.SwordItem implements IafTieredItem {

    private final CustomToolMaterial tier;

    public ItemStymphalianDagger() {
        super(IafToolMaterials.vanilla(IafItemRegistry.STYMHALIAN_SWORD_TOOL_MATERIAL), 3, -1.0F, IafToolMaterials.properties(IafItemRegistry.STYMHALIAN_SWORD_TOOL_MATERIAL));
        this.tier = IafItemRegistry.STYMHALIAN_SWORD_TOOL_MATERIAL;
    }


    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity targetEntity, @NotNull LivingEntity attacker) {
        return super.hurtEnemy(stack, targetEntity, attacker);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Item.TooltipContext worldIn, java.util.List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("item.iceandfire.legendary_weapon.desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.iceandfire.stymphalian_bird_dagger.desc_0").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public CustomToolMaterial getTier() {
        return tier;
    }
}
