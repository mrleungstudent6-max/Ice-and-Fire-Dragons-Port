package paulevs.edenring.lib;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;

/** "edenring:smelting": a furnace recipe that makes more than one item (AbstractFurnaceBlockEntityMixin puts them into the slot) */
public final class CountedSmelting implements RecipeSerializer<SmeltingRecipe> {
	@Override
	public SmeltingRecipe fromJson(ResourceLocation id, JsonObject json) {
		return new SmeltingRecipe(id, GsonHelper.getAsString(json, "group", ""), CookingBookCategory.MISC,
			Ingredient.fromJson(json.get("ingredient")), ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")),
			GsonHelper.getAsFloat(json, "experience", 0.0F), GsonHelper.getAsInt(json, "cookingtime", 200));
	}

	// the recipe says it is a smelting recipe of the game: that serializer sends it
	@Override
	public SmeltingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
		return RecipeSerializer.SMELTING_RECIPE.fromNetwork(id, buffer);
	}

	@Override
	public void toNetwork(FriendlyByteBuf buffer, SmeltingRecipe recipe) {
		RecipeSerializer.SMELTING_RECIPE.toNetwork(buffer, recipe);
	}
}
