package dev.createemi.emi;

import java.util.ArrayList;
import java.util.List;

import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** Turns crafting recipes that mods generate only for recipe viewers into EMI crafting recipes. */
public final class EmiCrafting {

	private EmiCrafting() {}

	public static EmiRecipe of(CraftingRecipe recipe, ResourceLocation id) {
		EmiStack output = EmiStack.of(CreateEmiRecipe.getResultItem(recipe));
		List<Ingredient> ingredients = recipe.getIngredients();
		if (recipe instanceof ShapedRecipe shaped) {
			List<EmiIngredient> grid = new ArrayList<>();
			for (int i = 0; i < 9; i++)
				grid.add(EmiStack.EMPTY);
			for (int y = 0; y < shaped.getHeight(); y++)
				for (int x = 0; x < shaped.getWidth(); x++)
					grid.set(y * 3 + x, EmiIngredient.of(ingredients.get(y * shaped.getWidth() + x)));
			return new EmiCraftingRecipe(grid, output, id, false);
		}
		return new EmiCraftingRecipe(ingredients.stream().map(EmiIngredient::of).toList(), output, id, true);
	}
}
