package com.github.alexthe666.iceandfire.fabric;

import com.github.alexthe666.iceandfire.forge.client.extensions.common.IClientItemExtensions;
import com.github.alexthe666.iceandfire.forge.common.extensions.IForgeItem;
import com.github.alexthe666.iceandfire.item.IafItemRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.IdentityHashMap;
import java.util.Map;

/** The client extensions of the mod's items: item renderers and armor models */
public final class ClientItems {
    private static final Map<Item, IClientItemExtensions> EXTENSIONS = new IdentityHashMap<>();

    private ClientItems() {
    }

    static void register() {
        for (var entry : IafItemRegistry.ITEMS.getEntries()) {
            if (!(entry.get() instanceof IForgeItem hooks)) {
                continue;
            }
            Item item = entry.get();
            hooks.initializeClient(extensions -> EXTENSIONS.put(item, extensions));
            IClientItemExtensions extensions = EXTENSIONS.get(item);
            if (extensions != null && !(item instanceof ArmorItem)) {
                BuiltinItemRendererRegistry.INSTANCE.register(item, (stack, mode, poseStack, buffers, light, overlay) -> {
                    BlockEntityWithoutLevelRenderer renderer = extensions.getCustomRenderer();
                    if (renderer != null) {
                        renderer.renderByItem(stack, mode, poseStack, buffers, light, overlay);
                    }
                });
            }
        }
    }

    /** ForgeHooksClient.getArmorModel: the item's own model in the pose and with the visible parts of the default one */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static HumanoidModel<?> armorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        IClientItemExtensions extensions = EXTENSIONS.get(stack.getItem());
        HumanoidModel<?> model = extensions == null ? original : extensions.getHumanoidArmorModel(entity, stack, slot, original);
        if (model != original) {
            original.copyPropertiesTo((HumanoidModel) model);
            model.head.visible = original.head.visible;
            model.hat.visible = original.hat.visible;
            model.body.visible = original.body.visible;
            model.rightArm.visible = original.rightArm.visible;
            model.leftArm.visible = original.leftArm.visible;
            model.rightLeg.visible = original.rightLeg.visible;
            model.leftLeg.visible = original.leftLeg.visible;
        }
        return model;
    }
}
