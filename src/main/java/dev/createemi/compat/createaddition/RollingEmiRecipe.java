package dev.createemi.compat.createaddition;

import com.mrh0.createaddition.recipe.rolling.RollingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Rolling mill. Port of Create Crafts &amp; Additions' RollingMillCategory (MIT, mrh0). */
public class RollingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedRollingMill MILL = new AnimatedRollingMill();

	public RollingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends RollingRecipe> holder) {
		super(category, holder.id(), 177, 53);
		RollingRecipe recipe = holder.value();
		inputs.add(ing(recipe.getIngredient()));
		outputs.add(stack(recipe.getResultStack()));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_ARROW, 85, 32);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 43, 4);
		scene(widgets, g -> MILL.draw(g, 48, 27));
		slot(widgets, inputs.get(0), 15, 9);
		outputSlot(widgets, outputs.get(0), 140, 28);
	}
}
