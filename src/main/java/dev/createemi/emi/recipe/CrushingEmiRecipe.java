package dev.createemi.emi.recipe;

import com.simibubi.create.content.kinetics.crusher.AbstractCrushingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedCrushingWheels;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.createmod.catnip.layout.LayoutHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

public class CrushingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedCrushingWheels WHEELS = new AnimatedCrushingWheels();

	public CrushingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends AbstractCrushingRecipe> holder) {
		this(category, holder.id(), holder.value());
	}

	public CrushingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, AbstractCrushingRecipe recipe) {
		super(category, id, 177, 100);
		inputs.add(ing(recipe.getIngredients().get(0)));
		for (ProcessingOutput output : recipe.getRollableResults())
			outputs.add(output(output));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 72, 7);
		scene(widgets, g -> WHEELS.draw(g, 62, 59));

		slot(widgets, inputs.get(0), 51, 3);

		int xOffset = width / 2;
		LayoutHelper layout = LayoutHelper.centeredHorizontal(outputs.size(), 1, 18, 18, 1);
		for (EmiStack output : outputs) {
			outputSlot(widgets, output, xOffset + layout.getX() + 1, 86 + layout.getY() + 1);
			layout.next();
		}
	}
}
