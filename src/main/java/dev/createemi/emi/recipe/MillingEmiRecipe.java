package dev.createemi.emi.recipe;

import com.simibubi.create.content.kinetics.crusher.AbstractCrushingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedMillstone;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.item.crafting.RecipeHolder;

public class MillingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedMillstone MILLSTONE = new AnimatedMillstone();

	public MillingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends AbstractCrushingRecipe> holder) {
		super(category, holder.id(), 177, 53);
		AbstractCrushingRecipe recipe = holder.value();
		inputs.add(ing(recipe.getIngredients().get(0)));
		for (ProcessingOutput output : recipe.getRollableResults())
			outputs.add(output(output));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_ARROW, 85, 32);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 43, 4);
		scene(widgets, g -> MILLSTONE.draw(g, 48, 27));

		slot(widgets, inputs.get(0), 15, 9);
		boolean single = outputs.size() == 1;
		for (int i = 0; i < outputs.size(); i++) {
			int xOffset = i % 2 == 0 ? 0 : 19;
			int yOffset = (i / 2) * -19;
			outputSlot(widgets, outputs.get(i), single ? 139 : 133 + xOffset, 27 + yOffset);
		}
	}
}
