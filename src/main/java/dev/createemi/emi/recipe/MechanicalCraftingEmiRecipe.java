package dev.createemi.emi.recipe;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedCrafter;
import dev.createemi.emi.CreateEmiRecipe;
import dev.createemi.emi.ScaledSlotWidget;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** Mechanical crafting and automated (crafter) crafting. Port of Create's MechanicalCraftingCategory. */
public class MechanicalCraftingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedCrafter CRAFTER = new AnimatedCrafter();
	private static final int MAX_SIZE = 100;

	private final List<Ingredient> grid;
	private final int gridWidth;
	private final int gridHeight;
	private final float scale;
	private final int amount;

	public MechanicalCraftingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends CraftingRecipe> holder) {
		super(category, holder.id(), 177, 107);
		CraftingRecipe recipe = holder.value();
		grid = recipe.getIngredients();
		gridWidth = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 1;
		gridHeight = recipe instanceof ShapedRecipe shaped ? shaped.getHeight() : 1;
		scale = Math.min(1, MAX_SIZE / (19f * Math.max(gridWidth, gridHeight)));

		int count = 0;
		for (Ingredient ingredient : grid) {
			if (ingredient.isEmpty())
				continue;
			inputs.add(ing(ingredient));
			count++;
		}
		amount = count;
		outputs.add(stack(getResultItem(recipe)));
	}

	private int xPadding() {
		return 3 + 50 - (int) (scale * gridWidth * 19 * .5);
	}

	private int yPadding() {
		return 3 + 50 - (int) (scale * gridHeight * 19 * .5);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		int x = xPadding();
		int y = yPadding();

		// scaled slot backgrounds
		scene(widgets, g -> {
			PoseStack ms = g.pose();
			ms.pushPose();
			ms.translate(x, y, 0);
			for (int row = 0; row < gridHeight; row++)
				for (int col = 0; col < gridWidth; col++) {
					int index = row * gridWidth + col;
					if (index >= grid.size())
						break;
					if (grid.get(index).isEmpty())
						continue;
					ms.pushPose();
					ms.translate(col * 19 * scale, row * 19 * scale, 0);
					ms.scale(scale, scale, scale);
					AllGuiTextures.JEI_SLOT.render(g, 0, 0);
					ms.popPose();
				}
			ms.popPose();
		});

		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 128, 59);
		scene(widgets, g -> {
			CRAFTER.draw(g, 129, 25);
			PoseStack ms = g.pose();
			ms.pushPose();
			ms.translate(0, 0, 300);
			g.drawString(Minecraft.getInstance().font, amount + "", 142, 39, 0xFFFFFF);
			ms.popPose();
		});

		for (int i = 0; i < grid.size(); i++) {
			Ingredient ingredient = grid.get(i);
			if (ingredient.isEmpty())
				continue;
			float f = 19 * scale;
			int xPosition = (int) (x + 1 + (i % gridWidth) * f);
			int yPosition = (int) (y + 1 + (i / gridWidth) * f);
			widgets.add(new ScaledSlotWidget(EmiIngredient.of(ingredient), xPosition, yPosition, scale));
		}

		outputSlot(widgets, outputs.get(0), 134, 81);
	}
}
