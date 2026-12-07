package dev.createemi.compat.createbigcannons;

import java.util.List;

import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Base for Create Big Cannons' in-world block recipes (they are not vanilla recipes and have no id). */
abstract class CbcBlockEmiRecipe extends CreateEmiRecipe {

	protected CbcBlockEmiRecipe(EmiRecipeCategory category, ResourceLocation id, int width, int height) {
		super(category, id, width, height);
	}

	static EmiIngredient items(List<ItemStack> stacks) {
		return EmiIngredient.of(stacks.stream().filter(s -> !s.isEmpty()).map(EmiStack::of).toList());
	}
}
