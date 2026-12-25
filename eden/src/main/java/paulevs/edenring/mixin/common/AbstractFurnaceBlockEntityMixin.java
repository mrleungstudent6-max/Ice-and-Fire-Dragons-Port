package paulevs.edenring.mixin.common;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Recipes that make more than one item: the game adds one, whatever the recipe says */
@Mixin(AbstractFurnaceBlockEntity.class)
public class AbstractFurnaceBlockEntityMixin {
	@Inject(method = "canBurn", at = @At("RETURN"), cancellable = true)
	private static void eden_canBurn(RegistryAccess registries, RecipeHolder<?> recipe, NonNullList<ItemStack> items, int maxStackSize, CallbackInfoReturnable<Boolean> info) {
		if (!info.getReturnValueZ() || recipe == null) return;
		int count = recipe.value().getResultItem(registries).getCount();
		ItemStack slot = items.get(2);
		if (count > 1 && !slot.isEmpty() && slot.getCount() + count > Math.min(maxStackSize, slot.getMaxStackSize())) info.setReturnValue(false);
	}

	@Inject(method = "burn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;grow(I)V"))
	private static void eden_burn(RegistryAccess registries, RecipeHolder<?> recipe, NonNullList<ItemStack> items, int maxStackSize, CallbackInfoReturnable<Boolean> info) {
		int count = recipe.value().getResultItem(registries).getCount();
		if (count > 1) items.get(2).grow(count - 1);
	}
}
