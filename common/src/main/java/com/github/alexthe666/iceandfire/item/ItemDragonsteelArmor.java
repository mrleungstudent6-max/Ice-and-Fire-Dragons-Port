package com.github.alexthe666.iceandfire.item;

import net.minecraft.world.item.ArmorMaterial;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelFireArmor;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelIceArmor;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelLightningArmor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static com.github.alexthe666.iceandfire.item.IafItemRegistry.*;

public class ItemDragonsteelArmor extends ArmorItem implements IProtectAgainstDragonItem, IafArmorTextureItem, IafStackStatsItem {

    private final IafArmorMaterial material;

    public ItemDragonsteelArmor(IafArmorMaterial material, int renderIndex, ArmorItem.Type slot) {
        super(material.holder(), slot, new Item.Properties().durability(material.getDurabilityForType(slot))/*.tab(IceAndFire.TAB_ITEMS)*/);
        this.material = material;
    }

    public IafArmorMaterial iafMaterial() {
        return material;
    }



    // The defense comes from the config, which loads after the items are registered
    @Override
    public @NotNull ItemAttributeModifiers getDefaultAttributeModifiers(@NotNull ItemStack stack) {
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(this.type.getSlot());
        UUID id = switch (this.type) {
            case BOOTS -> UUID.fromString("845DB27C-C624-495F-8C9F-6020A9A58B6B");
            case LEGGINGS -> UUID.fromString("D8499B04-0E66-4726-AB29-64469D734E0D");
            case CHESTPLATE -> UUID.fromString("9F3D476D-C118-4544-8365-64846904B48E");
            case HELMET -> UUID.fromString("2AD3F246-FEE1-4E67-B886-69FD380BB150");
            case BODY -> UUID.fromString("C1C72771-8B8E-BA4A-ACE0-81A93C8928B2");
        };
        return ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(id, "Armor modifier", material.getDefenseForType(this.type), AttributeModifier.Operation.ADD_VALUE), group)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, "Armor toughness", material.getToughness(), AttributeModifier.Operation.ADD_VALUE), group)
                .build();
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        if (this.type != null) {
            return material.getDurabilityForType(this.type);
        }
        return stack.getOrDefault(net.minecraft.core.component.DataComponents.MAX_DAMAGE, 0);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("item.dragonscales_armor.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public int getDefense() {
        return this.material.getDefenseForType(this.getType());
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        if (material == DRAGONSTEEL_FIRE_ARMOR_MATERIAL) {
            return new ResourceLocation("iceandfire:textures/models/armor/armor_dragonsteel_fire" + (slot == EquipmentSlot.LEGS ? "_legs.png" : ".png"));
        } else if (material == DRAGONSTEEL_ICE_ARMOR_MATERIAL) {
            return new ResourceLocation("iceandfire:textures/models/armor/armor_dragonsteel_ice" + (slot == EquipmentSlot.LEGS ? "_legs.png" : ".png"));
        } else {
            return new ResourceLocation("iceandfire:textures/models/armor/armor_dragonsteel_lightning" + (slot == EquipmentSlot.LEGS ? "_legs.png" : ".png"));
        }
    }
}
