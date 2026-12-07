package dev.createemi.emi.recipe;

import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedDeployer;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.item.crafting.RecipeHolder;

public class DeployingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedDeployer DEPLOYER = new AnimatedDeployer();

	private final boolean keepHeldItem;

	public DeployingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends ItemApplicationRecipe> holder) {
		super(category, holder.id(), 177, 70);
		ItemApplicationRecipe recipe = holder.value();
		inputs.add(ing(recipe.getProcessedItem()));
		keepHeldItem = recipe.shouldKeepHeldItem();
		if (keepHeldItem)
			catalysts.add(ing(recipe.getRequiredHeldItem()));
		else
			inputs.add(ing(recipe.getRequiredHeldItem()));
		for (ProcessingOutput output : recipe.getRollableResults())
			outputs.add(output(output));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 62, 57);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 126, 29 + (outputs.size() > 2 ? -19 : 0));
		scene(widgets, g -> DEPLOYER.draw(g, width / 2 - 13, 22));

		slot(widgets, inputs.get(0), 27, 51);
		SlotWidget hand = slot(widgets, keepHeldItem ? catalysts.get(0) : inputs.get(1), 51, 5);
		if (keepHeldItem)
			hand.appendTooltip(notConsumedTooltip());

		boolean single = outputs.size() == 1;
		for (int i = 0; i < outputs.size(); i++) {
			int xOffset = i % 2 == 0 ? 0 : 19;
			int yOffset = (i / 2) * -19;
			outputSlot(widgets, outputs.get(i), single ? 132 : 132 + xOffset, 51 + yOffset);
		}
	}
}
