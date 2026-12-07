package dev.createemi.emi.recipe;

import java.util.List;

import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedPress;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.item.crafting.RecipeHolder;

public class PressingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedPress PRESS = new AnimatedPress(false);
	/** Extra space on top: EMI has no header padding, so the press would poke out of the recipe frame. */
	private static final int TOP = 16;

	public PressingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends PressingRecipe> holder) {
		super(category, holder.id(), 177, 70 + TOP);
		PressingRecipe recipe = holder.value();
		inputs.add(ing(recipe.getIngredients().get(0)));
		for (ProcessingOutput output : recipe.getRollableResults())
			outputs.add(output(output));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 61, 41 + TOP);
		texture(widgets, AllGuiTextures.JEI_LONG_ARROW, 52, 54 + TOP);
		scene(widgets, g -> PRESS.draw(g, width / 2 - 17, 22 + TOP));

		slot(widgets, inputs.get(0), 27, 51 + TOP);
		for (int i = 0; i < outputs.size(); i++)
			outputSlot(widgets, outputs.get(i), 131 + 19 * i, 50 + TOP);
	}
}
