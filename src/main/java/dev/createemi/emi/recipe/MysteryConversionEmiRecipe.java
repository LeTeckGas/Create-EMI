package dev.createemi.emi.recipe;

import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class MysteryConversionEmiRecipe extends CreateEmiRecipe {

	public MysteryConversionEmiRecipe(EmiRecipeCategory category, ResourceLocation id, ItemStack input, ItemStack output) {
		super(category, id, 177, 50);
		inputs.add(EmiStack.of(input));
		outputs.add(EmiStack.of(output));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_LONG_ARROW, 52, 20);
		texture(widgets, AllGuiTextures.JEI_QUESTION_MARK, 77, 5);
		slot(widgets, inputs.get(0), 27, 17);
		outputSlot(widgets, outputs.get(0), 132, 17);
	}
}
