package dev.createemi.emi.recipe;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedSaw;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Stonecutting on the mechanical saw. All stonecutting results of one input are condensed into one
 * recipe, with at most 15 slots that cycle through the results (like Create's BlockCuttingCategory).
 */
public class BlockCuttingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedSaw SAW = new AnimatedSaw();

	private final Ingredient input;

	public BlockCuttingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, Ingredient input) {
		super(category, id, 177, 70);
		this.input = input;
		inputs.add(ing(input));
	}

	public Ingredient getInput() {
		return input;
	}

	public void addResult(ItemStack stack) {
		outputs.add(EmiStack.of(stack));
	}

	private List<List<EmiStack>> condensedOutputs() {
		List<List<EmiStack>> result = new ArrayList<>();
		for (int i = 0; i < outputs.size(); i++) {
			if (i < 15)
				result.add(new ArrayList<>());
			result.get(i % 15).add(outputs.get(i));
		}
		return result;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 31, 6);
		texture(widgets, AllGuiTextures.JEI_SHADOW, 33 - 17, 37 + 13);
		scene(widgets, g -> SAW.draw(g, 33, 37));

		slot(widgets, inputs.get(0), 5, 5);
		List<List<EmiStack>> condensed = condensedOutputs();
		for (int i = 0; i < condensed.size(); i++) {
			int xPos = 78 + (i % 5) * 19;
			int yPos = 48 + (i / 5) * -19;
			slot(widgets, EmiIngredient.of(condensed.get(i)), xPos, yPos).recipeContext(this);
		}
	}
}
