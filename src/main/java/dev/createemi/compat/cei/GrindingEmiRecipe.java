/*
 * Adapted from Create: Enchantment Industry's JEI integration
 * (plus.dragons.createenchantmentindustry.integration.jei), Copyright (C) 2025 DragonsPlus.
 * Modifications (port to EMI) Copyright (C) 2026 LeTeckGas.
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This file is free software: you can redistribute it and/or modify it under the terms of the
 * GNU Lesser General Public License as published by the Free Software Foundation, either
 * version 3 of the License, or (at your option) any later version. See LICENSE-LGPL.txt.
 * This file is distributed WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package dev.createemi.compat.cei;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import plus.dragons.createenchantmentindustry.common.kinetics.grindstone.GrindingRecipe;

/** Mechanical grindstone. Port of CEI's GrindingCategory. */
public class GrindingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedGrindstone GRINDSTONE = new AnimatedGrindstone();

	private final EmiIngredient fluidInput;
	private final boolean fluidOutput;

	public GrindingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends GrindingRecipe> holder) {
		super(category, holder.id(), 177, 70);
		GrindingRecipe recipe = holder.value();
		inputs.add(ing(recipe.getIngredients().get(0)));
		var fluids = recipe.getFluidIngredients();
		fluidInput = fluids.isEmpty() ? null : fluid(fluids.getFirst());
		if (fluidInput != null)
			inputs.add(fluidInput);

		List<FluidStack> fluidResults = recipe.getFluidResults();
		fluidOutput = !fluidResults.isEmpty();
		if (fluidOutput)
			outputs.add(fluid(fluidResults.getFirst()));
		for (ProcessingOutput output : recipe.getRollableResults())
			outputs.add(output(output));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 115, 5);
		texture(widgets, AllGuiTextures.JEI_SHADOW, 61, 52);
		scene(widgets, g -> GRINDSTONE.draw(g, 68, 32));

		slot(widgets, inputs.get(0), 27, 32);
		if (fluidInput != null)
			slot(widgets, fluidInput, 27, 51);
		for (int i = 0; i < outputs.size(); i++) {
			int xOffset = i % 2 == 0 ? 0 : 19;
			int yOffset = (i / 2) * -19;
			outputSlot(widgets, outputs.get(i), 130 + xOffset, 32 + yOffset);
		}
	}
}
