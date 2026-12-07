package dev.createemi.compat.createbigcannons;

import java.util.List;

import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import rbasamoyai.createbigcannons.compat.common_jei.IncompleteCannonBlockRecipe;

/**
 * Finishing incomplete cannon blocks by adding their parts.
 * Port of Create Big Cannons' IncompleteCannonBlockCategory (MIT, Cannoneers of Create).
 */
public class IncompleteCannonBlockEmiRecipe extends CbcBlockEmiRecipe {

	private static final String[] ROMANS = { "I", "II", "III", "IV", "V", "VI", "-" };

	public IncompleteCannonBlockEmiRecipe(EmiRecipeCategory category, ResourceLocation id, IncompleteCannonBlockRecipe recipe) {
		super(category, id, 177, 60);
		List<ItemStack> ingredients = recipe.ingredients();
		for (ItemStack stack : ingredients)
			inputs.add(EmiStack.of(stack));
		outputs.add(EmiStack.of(recipe.getResultBlock()));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_LONG_ARROW, 54, 44);
		int size = inputs.size();
		int numeralBase = width / 2 - 12 * size + 24;
		scene(widgets, g -> {
			var font = Minecraft.getInstance().font;
			for (int i = 1; i < size; i++) {
				Component num = Component.literal(ROMANS[Math.min(i - 1, 6)]);
				g.drawString(font, num, font.width(num) / -2 + numeralBase + 24 * (i - 1), 2, 0x888888, false);
			}
		});
		int base = width / 2 - 12 * size + 16;
		for (int i = 0; i < size; i++)
			slot(widgets, inputs.get(i), i == 0 ? 21 : base + 24 * i - 24, i == 0 ? 40 : 15);
		outputSlot(widgets, outputs.get(0), 141, 40);
	}
}
