package dev.createemi.emi.recipe;

import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedSaw;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.item.crafting.RecipeHolder;

public class SawingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedSaw SAW = new AnimatedSaw();

	public SawingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends CuttingRecipe> holder) {
		super(category, holder.id(), 177, 70);
		CuttingRecipe recipe = holder.value();
		inputs.add(ing(recipe.getIngredients().get(0)));
		for (ProcessingOutput output : recipe.getRollableResults())
			outputs.add(output(output));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 70, 6);
		texture(widgets, AllGuiTextures.JEI_SHADOW, 72 - 17, 42 + 13);
		scene(widgets, g -> SAW.draw(g, 72, 42));

		slot(widgets, inputs.get(0), 44, 5);
		for (int i = 0; i < outputs.size(); i++) {
			int xOffset = i % 2 == 0 ? 0 : 19;
			int yOffset = (i / 2) * -19;
			outputSlot(widgets, outputs.get(i), 118 + xOffset, 48 + yOffset);
		}
	}
}
