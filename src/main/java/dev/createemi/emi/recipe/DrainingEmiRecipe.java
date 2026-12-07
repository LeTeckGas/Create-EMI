package dev.createemi.emi.recipe;

import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedItemDrain;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

public class DrainingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedItemDrain DRAIN = new AnimatedItemDrain();

	private final FluidStack fluidResult;

	public DrainingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, EmptyingRecipe recipe) {
		super(category, id, 177, 50);
		fluidResult = recipe.getResultingFluid();
		inputs.add(ing(recipe.getIngredients().get(0)));
		outputs.add(fluid(fluidResult));
		outputs.add(stack(getResultItem(recipe)));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 62, 37);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 73, 4);
		scene(widgets, g -> DRAIN.withFluid(fluidResult).draw(g, width / 2 - 13, 40));

		slot(widgets, inputs.get(0), 27, 8);
		outputSlot(widgets, outputs.get(0), 132, 8);
		outputSlot(widgets, outputs.get(1), 132, 27);
	}
}
