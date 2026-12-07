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

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.api.AssemblyStep;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** Sequenced assembly steps of CEI. Port of its AssemblyGrindingCategory and AssemblyPrintingCategory. */
public final class CeiSteps {

	private CeiSteps() {}

	private static void slot(WidgetHolder widgets, dev.emi.emi.api.stack.EmiIngredient ingredient, int x, int y) {
		widgets.addDrawable(x - 1, y - 1, 18, 18, (g, mx, my, d) -> AllGuiTextures.JEI_SLOT.render(g, 0, 0));
		widgets.addSlot(ingredient, x - 1, y - 1).drawBack(false);
	}

	public static class Grinding implements AssemblyStep {
		private final AnimatedGrindstone grindstone = new AnimatedGrindstone();

		@Override
		public int getWidth() {
			return 25;
		}

		@Override
		public void addWidgets(WidgetHolder widgets, SequencedRecipe<?> step, int x) {
			List<SizedFluidIngredient> fluids = step.getRecipe().getFluidIngredients();
			if (!fluids.isEmpty())
				slot(widgets, CreateEmiRecipe.fluid(fluids.getFirst()), x + 4, 15);
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			PoseStack ms = graphics.pose();
			grindstone.offset = index;
			ms.pushPose();
			ms.translate(-7, 48.5f, 0);
			ms.scale(.6f, .6f, .6f);
			grindstone.draw(graphics, getWidth() / 2, 30);
			ms.popPose();
		}
	}

	public static class Printing implements AssemblyStep {
		private final AnimatedPrinter printer = new AnimatedPrinter();

		@Override
		public int getWidth() {
			return 36;
		}

		@Override
		public void addWidgets(WidgetHolder widgets, SequencedRecipe<?> step, int x) {
			List<Ingredient> ingredients = step.getRecipe().getIngredients();
			if (ingredients.size() > 1)
				slot(widgets, CreateEmiRecipe.ing(ingredients.get(1)), x, 15);
			List<SizedFluidIngredient> fluids = step.getRecipe().getFluidIngredients();
			if (!fluids.isEmpty())
				slot(widgets, CreateEmiRecipe.fluid(fluids.getFirst()), x + 18, 15);
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			List<SizedFluidIngredient> fluids = step.getRecipe().getFluidIngredients();
			FluidStack fluid = fluids.isEmpty() || fluids.getFirst().getFluids().length == 0
				? FluidStack.EMPTY : fluids.getFirst().getFluids()[0];
			PoseStack ms = graphics.pose();
			printer.offset = index;
			ms.pushPose();
			ms.translate(-7, 50, 0);
			ms.scale(.75f, .75f, .75f);
			printer.withFluid(fluid).draw(graphics, getWidth() / 2, 0);
			ms.popPose();
		}
	}
}
