package dev.createemi.emi.recipe;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItemComponent;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class PolishingEmiRecipe extends CreateEmiRecipe {

	private final ItemStack renderedSandpaper;

	public PolishingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends SandPaperPolishingRecipe> holder) {
		super(category, holder.id(), 177, 55);
		SandPaperPolishingRecipe recipe = holder.value();
		inputs.add(ing(recipe.getIngredients().get(0)));
		outputs.add(output(recipe.getRollableResults().get(0)));

		renderedSandpaper = AllItems.SAND_PAPER.asStack();
		ItemStack[] matching = recipe.getIngredients().get(0).getItems();
		if (matching.length > 0) {
			renderedSandpaper.set(AllDataComponents.SAND_PAPER_POLISHING, new SandPaperItemComponent(matching[0]));
			renderedSandpaper.set(AllDataComponents.SAND_PAPER_JEI, Unit.INSTANCE);
		}
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 61, 21);
		texture(widgets, AllGuiTextures.JEI_LONG_ARROW, 52, 32);
		scene(widgets, g -> GuiGameElement.of(renderedSandpaper)
			.<GuiGameElement.GuiRenderBuilder>at(width / 2 - 16, 0, 0)
			.scale(2)
			.render(g));

		slot(widgets, inputs.get(0), 27, 29);
		outputSlot(widgets, outputs.get(0), 132, 29);
	}
}
