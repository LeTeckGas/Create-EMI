package dev.createemi.emi.recipe;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.createemi.api.AssemblyStep;
import dev.createemi.api.AssemblySteps;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Sequenced assembly: shows every step as an animated column (I, II, III, ...),
 * the loop count, and the junk chance. Port of Create's SequencedAssemblyCategory.
 */
public class SequencedAssemblyEmiRecipe extends CreateEmiRecipe {

	private static final String[] ROMANS = { "I", "II", "III", "IV", "V", "VI", "-" };
	private static final int MARGIN = 3;

	private final SequencedAssemblyRecipe recipe;
	private final List<SequencedRecipe<?>> sequence;
	private final List<AssemblyStep> steps = new ArrayList<>();
	private final boolean singleOutput;
	private final int loops;

	public SequencedAssemblyEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends SequencedAssemblyRecipe> holder) {
		super(category, holder.id(), 180, 115);
		this.recipe = holder.value();
		this.sequence = recipe.getSequence();
		this.singleOutput = recipe.getOutputChance() == 1;
		this.loops = recipe.getLoops();

		for (SequencedRecipe<?> step : sequence)
			steps.add(AssemblySteps.get(step));

		inputs.add(ing(recipe.getIngredient()));
		// extra ingredients of every step, once per loop (for the recipe tree / cost calculation)
		for (int loop = 0; loop < loops; loop++) {
			for (SequencedRecipe<?> step : sequence) {
				List<Ingredient> ingredients = step.getRecipe().getIngredients();
				for (Ingredient ingredient : ingredients.subList(Math.min(1, ingredients.size()), ingredients.size()))
					if (!ingredient.isEmpty())
						inputs.add(ing(ingredient));
				for (SizedFluidIngredient fluidIngredient : step.getRecipe().getFluidIngredients())
					inputs.add(fluid(fluidIngredient));
			}
		}

		EmiStack result = stack(getResultItem(recipe));
		if (!singleOutput)
			result.setChance(recipe.getOutputChance());
		outputs.add(result);
	}

	private int totalStepWidth() {
		int width = 0;
		for (AssemblyStep step : steps)
			width += step.getWidth() + MARGIN;
		return width - MARGIN;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		Font font = Minecraft.getInstance().font;
		int xOffset = singleOutput ? 0 : -7;
		int stepsStart = this.width / 2 - totalStepWidth() / 2;

		// arrow, junk slot, loop counter
		texture(widgets, AllGuiTextures.JEI_LONG_ARROW, 52 + xOffset, 79 + 15);
		if (!singleOutput) {
			texture(widgets, AllGuiTextures.JEI_CHANCE_SLOT, 150 + xOffset, 75 + 15);
			scene(widgets, g -> {
				Component q = Component.literal("?").withStyle(ChatFormatting.BOLD);
				g.drawString(font, q, font.width(q) / -2 + 8 + 150 + xOffset, 2 + 78 + 15, 0xefefef);
			});
			float junk = 1 - recipe.getOutputChance();
			widgets.addTooltipText(List.of(CreateLang.translateDirect("recipe.assembly.junk"), chanceComponent(junk)),
				150 + xOffset, 90, 18, 18);
		}
		if (loops > 1) {
			scene(widgets, g -> {
				PoseStack ms = g.pose();
				ms.pushPose();
				ms.translate(15, 9 + 15, 0);
				AllIcons.I_SEQ_REPEAT.render(g, 50 + xOffset, 75);
				g.drawString(font, Component.literal("x" + loops), 66 + xOffset, 80, 0x888888, false);
				ms.popPose();
			});
			widgets.addTooltipText(List.of(CreateLang.translateDirect("recipe.assembly.repeat", loops)),
				55 + xOffset + 10, 92 + 5, 40, 18);
		}

		// step columns: numeral + animated machine
		scene(widgets, g -> {
			PoseStack ms = g.pose();
			ms.pushPose();
			ms.translate(stepsStart, 0, 0);
			for (int i = 0; i < sequence.size(); i++) {
				AssemblyStep step = steps.get(i);
				int subWidth = step.getWidth();
				MutableComponent numeral = Component.literal(ROMANS[Math.min(i, 6)]);
				g.drawString(font, numeral, font.width(numeral) / -2 + subWidth / 2, 2, 0x888888, false);
				step.draw(g, sequence.get(i), i);
				ms.translate(subWidth + MARGIN, 0, 0);
			}
			ms.popPose();
		});

		// slots: input, output, and per-step ingredients
		slot(widgets, inputs.get(0), 27 + xOffset, 91);
		outputSlot(widgets, outputs.get(0), 132 + xOffset, 91);

		int x = stepsStart;
		for (int i = 0; i < sequence.size(); i++) {
			AssemblyStep step = steps.get(i);
			step.addWidgets(widgets, sequence.get(i), x);
			x += step.getWidth() + MARGIN;
		}

		// step tooltips ("Step 1: Pressing")
		// added after the slots: EMI shows the tooltip of the first widget under the mouse
		x = stepsStart;
		for (int i = 0; i < sequence.size(); i++) {
			AssemblyStep step = steps.get(i);
			List<Component> tooltip = new ArrayList<>();
			tooltip.add(CreateLang.translateDirect("recipe.assembly.step", i + 1));
			try {
				tooltip.add(sequence.get(i).getAsAssemblyRecipe()
					.getDescriptionForAssembly()
					.plainCopy()
					.withStyle(ChatFormatting.DARK_GREEN));
			} catch (RuntimeException ignored) {
			}
			widgets.addTooltipText(tooltip, x, 6, step.getWidth(), 78);
			x += step.getWidth() + MARGIN;
		}
	}

	private static MutableComponent chanceComponent(float chance) {
		String number = chance < 0.01 ? "<1" : chance > 0.99 ? ">99" : String.valueOf(Math.round(chance * 100));
		return CreateLang.translateDirect("recipe.processing.chance", number)
			.withStyle(ChatFormatting.GOLD);
	}
}
