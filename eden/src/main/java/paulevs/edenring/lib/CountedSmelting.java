package paulevs.edenring.lib;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmeltingRecipe;

/** "edenring:smelting": a furnace recipe that makes more than one item (AbstractFurnaceBlockEntityMixin puts them into the slot) */
public final class CountedSmelting implements RecipeSerializer<SmeltingRecipe> {
	private static final Codec<SmeltingRecipe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.STRING.optionalFieldOf("group", "").forGetter(SmeltingRecipe::getGroup),
		Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.getIngredients().get(0)),
		net.minecraft.world.item.crafting.CraftingRecipeCodecs.ITEMSTACK_OBJECT_CODEC.fieldOf("result").forGetter(recipe -> recipe.getResultItem(null)),
		Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(AbstractCookingRecipe::getExperience),
		Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(AbstractCookingRecipe::getCookingTime)
	).apply(instance, (group, ingredient, result, experience, time) ->
		new SmeltingRecipe(group, CookingBookCategory.MISC, ingredient, result, experience, time)));

	@Override
	public Codec<SmeltingRecipe> codec() {
		return CODEC;
	}

	// the recipe says it is a smelting recipe of the game: that serializer sends it
	@Override
	public SmeltingRecipe fromNetwork(FriendlyByteBuf buffer) {
		return RecipeSerializer.SMELTING_RECIPE.fromNetwork(buffer);
	}

	@Override
	public void toNetwork(FriendlyByteBuf buffer, SmeltingRecipe recipe) {
		RecipeSerializer.SMELTING_RECIPE.toNetwork(buffer, recipe);
	}
}
