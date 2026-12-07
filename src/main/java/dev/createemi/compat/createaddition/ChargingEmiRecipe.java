package dev.createemi.compat.createaddition;

import com.mrh0.createaddition.recipe.charging.ChargingRecipe;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Tesla coil charging. Port of Create Crafts &amp; Additions' ChargingCategory (MIT, mrh0). */
public class ChargingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedTeslaCoil TESLA_COIL = new AnimatedTeslaCoil();

	private final int energy;

	public ChargingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends ChargingRecipe> holder) {
		super(category, holder.id(), 177, 53);
		ChargingRecipe recipe = holder.value();
		this.energy = recipe.getEnergy();
		inputs.add(ing(recipe.getIngredients().getFirst()));
		outputs.add(stack(recipe.getResultStack()));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_ARROW, 85, 32);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 43, 4);
		scene(widgets, g -> {
			TESLA_COIL.draw(g, 48, 27);
			g.drawString(Minecraft.getInstance().font, Util.format(energy) + "⚡", 86, 9, 0xFFFFFF);
		});
		slot(widgets, inputs.get(0), 15, 9);
		outputSlot(widgets, outputs.get(0), 140, 28);
	}
}
