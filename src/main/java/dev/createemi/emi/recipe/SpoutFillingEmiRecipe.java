package dev.createemi.emi.recipe;

import java.util.Arrays;
import java.util.List;

import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedSpout;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

public class SpoutFillingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedSpout SPOUT = new AnimatedSpout();

	private final List<FluidStack> fluids;

	public SpoutFillingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, FillingRecipe recipe) {
		super(category, id, 177, 70);
		inputs.add(ing(recipe.getIngredients().get(0)));
		inputs.add(fluid(recipe.getRequiredFluid()));
		outputs.add(stack(getResultItem(recipe)));
		fluids = Arrays.asList(recipe.getRequiredFluid().getFluids());
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 62, 57);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 126, 29);
		if (!fluids.isEmpty())
			scene(widgets, g -> SPOUT.withFluids(fluids).draw(g, width / 2 - 13, 22));

		slot(widgets, inputs.get(0), 27, 51);
		slot(widgets, inputs.get(1), 27, 32);
		outputSlot(widgets, outputs.get(0), 132, 51);
	}
}
