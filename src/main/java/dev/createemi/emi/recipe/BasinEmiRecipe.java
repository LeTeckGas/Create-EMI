package dev.createemi.emi.recipe;

import java.util.List;

import org.apache.commons.lang3.mutable.MutableInt;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.createemi.animation.AnimatedBlazeBurner;
import dev.createemi.animation.AnimatedMixer;
import dev.createemi.animation.AnimatedPress;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.createmod.catnip.data.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Basin recipes: mixing, packing (compacting), automated shapeless / brewing / square crafting.
 * Port of Create's BasinCategory, MixingCategory and PackingCategory.
 */
public class BasinEmiRecipe extends CreateEmiRecipe {

	public enum Type {
		MIXING(true, true, false, 103),
		AUTO_SHAPELESS(true, false, false, 85),
		AUTO_BREWING(true, true, false, 103),
		COMPACTING(false, true, false, 103),
		AUTO_SQUARE(false, false, true, 85);

		final boolean mixer;
		final boolean needsHeating;
		final boolean squareLayout;
		final int height;

		Type(boolean mixer, boolean needsHeating, boolean squareLayout, int height) {
			this.mixer = mixer;
			this.needsHeating = needsHeating;
			this.squareLayout = squareLayout;
			this.height = height;
		}
	}

	private static final AnimatedMixer MIXER = new AnimatedMixer();
	private static final AnimatedPress PRESS = new AnimatedPress(true);
	private static final AnimatedBlazeBurner HEATER = new AnimatedBlazeBurner();

	private final Type type;
	private final HeatCondition requiredHeat;
	private final int itemInputCount;
	private final int itemOutputCount;
	private final int fluidOutputCount;
	private final EmiStack blazeBurner = EmiStack.of(AllBlocks.BLAZE_BURNER.asStack());
	private final EmiStack blazeCake = EmiStack.of(AllItems.BLAZE_CAKE.asStack());

	public BasinEmiRecipe(EmiRecipeCategory category, Type type, RecipeHolder<? extends BasinRecipe> holder) {
		super(category, holder.id(), 177, type.height);
		this.type = type;
		BasinRecipe recipe = holder.value();
		this.requiredHeat = recipe.getRequiredHeat();

		if (type.squareLayout) {
			for (Ingredient ingredient : recipe.getIngredients())
				inputs.add(ing(ingredient));
			itemInputCount = inputs.size();
			outputs.add(stack(getResultItem(recipe)));
			itemOutputCount = 1;
			fluidOutputCount = 0;
		} else {
			List<Pair<Ingredient, MutableInt>> condensed = ItemHelper.condenseIngredients(recipe.getIngredients());
			for (Pair<Ingredient, MutableInt> pair : condensed)
				inputs.add(ing(pair.getFirst(), pair.getSecond().getValue()));
			itemInputCount = inputs.size();
			for (SizedFluidIngredient fluidIngredient : recipe.getFluidIngredients())
				inputs.add(fluid(fluidIngredient));

			for (ProcessingOutput result : recipe.getRollableResults())
				outputs.add(output(result));
			itemOutputCount = outputs.size();
			for (FluidStack fluidResult : recipe.getFluidResults())
				outputs.add(fluid(fluidResult));
			fluidOutputCount = recipe.getFluidResults().size();
		}

		if (!requiredHeat.testBlazeBurner(HeatLevel.KINDLED))
			catalysts.add(blazeCake);
	}

	/** Draws the machine above the basin. Addons with their own basin machine override this. */
	protected void drawMachine(GuiGraphics g) {
		if (type.mixer)
			MIXER.draw(g, width / 2 + 3, 34);
		else
			PRESS.draw(g, width / 2 + 3, 34);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		boolean noHeat = requiredHeat == HeatCondition.NONE;

		// background decorations
		if (type.squareLayout) {
			texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 136, 32);
			texture(widgets, AllGuiTextures.JEI_SHADOW, 81, 68);
		} else {
			int vRows = (1 + fluidOutputCount + itemOutputCount) / 2;
			if (vRows <= 2)
				texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 136, -19 * (vRows - 1) + 32);
			texture(widgets, noHeat ? AllGuiTextures.JEI_SHADOW : AllGuiTextures.JEI_LIGHT, 81, 58 + (noHeat ? 10 : 30));

			if (type.needsHeating) {
				texture(widgets, noHeat ? AllGuiTextures.JEI_NO_HEAT_BAR : AllGuiTextures.JEI_HEAT_BAR, 4, 80);
				scene(widgets, g -> g.drawString(Minecraft.getInstance().font,
					CreateLang.translateDirect(requiredHeat.getTranslationKey()), 9, 86, requiredHeat.getColor(), false));
			}
		}

		// 3D scene
		scene(widgets, g -> {
			if (requiredHeat != HeatCondition.NONE)
				HEATER.withHeat(requiredHeat.visualizeAsBlazeBurner())
					.draw(g, width / 2 + 3, 55);
			drawMachine(g);
		});

		// slots
		if (type.squareLayout) {
			int size = itemInputCount;
			int rows = size == 4 ? 2 : 3;
			for (int i = 0; i < size; i++)
				slot(widgets, inputs.get(i), (rows == 2 ? 27 : 18) + (i % rows) * 19, 51 - (i / rows) * 19);
			outputSlot(widgets, outputs.get(0), 142, 51);
		} else {
			int size = inputs.size();
			int xOffset = size < 3 ? (3 - size) * 19 / 2 : 0;
			for (int i = 0; i < size; i++)
				slot(widgets, inputs.get(i), 17 + xOffset + (i % 3) * 19, 51 - (i / 3) * 19);

			size = outputs.size();
			for (int i = 0; i < size; i++) {
				int xPosition = 142 - (size % 2 != 0 && i == size - 1 ? 0 : i % 2 == 0 ? 10 : -9);
				int yPosition = -19 * (i / 2) + 51;
				outputSlot(widgets, outputs.get(i), xPosition, yPosition);
			}
		}

		if (!requiredHeat.testBlazeBurner(HeatLevel.NONE))
			slot(widgets, blazeBurner, 134, 81, null);
		if (!requiredHeat.testBlazeBurner(HeatLevel.KINDLED))
			slot(widgets, blazeCake, 153, 81, null).catalyst(true);
	}
}
