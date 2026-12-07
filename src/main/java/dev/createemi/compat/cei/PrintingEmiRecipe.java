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

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.neoforge.NeoForgeEmiStack;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Printer: base item + ink fluid, with a template item that is not consumed.
 * Port of CEI's PrintingCategory; the recipe variants (standard, enchanted book, address, ...)
 * are built in {@link CeiCompat}.
 */
public class PrintingEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedPrinter PRINTER = new AnimatedPrinter();

	private final EmiIngredient base;
	private final EmiIngredient template;
	private final EmiIngredient fluid;
	private final EmiIngredient output;
	private final FluidStack displayFluid;
	private final List<Component> baseTooltip;
	private final List<Component> templateTooltip;
	private final List<Component> outputTooltip;

	public PrintingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, EmiIngredient base, EmiIngredient template,
		EmiIngredient fluid, EmiIngredient output, @Nullable Component baseTooltip, @Nullable Component templateTooltip,
		@Nullable Component outputTooltip) {
		super(category, id, 177, 70);
		this.base = base;
		this.template = template;
		this.fluid = fluid;
		this.output = output;
		this.baseTooltip = baseTooltip == null ? List.of() : List.of(baseTooltip);
		this.templateTooltip = templateTooltip == null ? List.of() : List.of(templateTooltip);
		this.outputTooltip = outputTooltip == null ? List.of() : List.of(outputTooltip);
		inputs.add(base);
		inputs.add(fluid);
		catalysts.add(template);
		for (EmiStack stack : output.getEmiStacks())
			outputs.add(stack);
		FluidStack first = FluidStack.EMPTY;
		for (EmiStack stack : fluid.getEmiStacks()) {
			if (stack.getKey() instanceof net.minecraft.world.level.material.Fluid f) {
				first = new FluidStack(f, (int) Math.max(1, stack.getAmount()));
				break;
			}
		}
		this.displayFluid = first;
	}

	public PrintingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, EmiIngredient base, EmiIngredient template,
		EmiIngredient fluid, EmiIngredient output) {
		this(category, id, base, template, fluid, output, null, null, null);
	}

	/** Fluids from a CEI data map (fluid -> amount). */
	static EmiIngredient fluids(List<com.mojang.datafixers.util.Pair<net.minecraft.world.level.material.Fluid, Integer>> entries) {
		List<EmiStack> stacks = new ArrayList<>();
		for (var pair : entries)
			stacks.add(NeoForgeEmiStack.of(new FluidStack(pair.getFirst(), pair.getSecond())));
		return EmiIngredient.of(stacks);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 62, 57);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 126, 29);
		scene(widgets, g -> PRINTER.withFluid(displayFluid).draw(g, width / 2 - 13, 22));

		tooltip(slot(widgets, base, 27, 51), baseTooltip);
		tooltip(slot(widgets, template, 51, 5).catalyst(true), templateTooltip);
		slot(widgets, fluid, 27, 32);
		tooltip(slot(widgets, output, 132, 51).recipeContext(this), outputTooltip);
	}

	private static void tooltip(SlotWidget slot, List<Component> lines) {
		if (!lines.isEmpty())
			slot.appendTooltip(lines.get(0));
	}
}
