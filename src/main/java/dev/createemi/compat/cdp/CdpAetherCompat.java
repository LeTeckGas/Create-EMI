/*
 * Adapted from Create: Dragons Plus's JEI integration
 * (plus.dragons.createdragonsplus.integration.aether.integration.jei), Copyright (C) 2025 DragonsPlus.
 * Modifications (port to EMI) Copyright (C) 2026 LeTeckGas.
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This file is free software: you can redistribute it and/or modify it under the terms of the
 * GNU Lesser General Public License as published by the Free Software Foundation, either
 * version 3 of the License, or (at your option) any later version. See LICENSE-LGPL.txt.
 * This file is distributed WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package dev.createemi.compat.cdp;

import java.util.ArrayList;
import java.util.List;

import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.aetherteam.aether.recipe.recipes.item.AbstractAetherCookingRecipe;
import com.aetherteam.aether.recipe.recipes.item.AltarRepairRecipe;
import com.aetherteam.aether.recipe.recipes.item.IncubationRecipe;
import com.simibubi.create.AllItems;

import dev.createemi.emi.CreateEmiCategory;
import dev.createemi.emi.CreateEmiPlugin;
import dev.createemi.emi.recipe.FanEmiRecipe;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import plus.dragons.createdragonsplus.integration.ModIntegration;
import plus.dragons.createdragonsplus.integration.aether.common.kinetics.fan.enchanting.AetherCookingRecipeResults;
import plus.dragons.createdragonsplus.integration.aether.config.CDPAetherConfig;

/**
 * Create: Dragons Plus fan processing with the Aether's golden aercloud (bulk enchanting and moa incubation).
 * Only loaded when both Create: Dragons Plus and the Aether are installed.
 */
public final class CdpAetherCompat {

	private CdpAetherCompat() {}

	private static void aercloud(GuiGraphics g) {
		FanEmiRecipe.renderAttached(g, GuiGameElement.of(AetherBlocks.GOLDEN_AERCLOUD.get().defaultBlockState()));
	}

	public static void register(EmiRegistry registry) {
		if (!ModIntegration.AETHER.enabled() || !CreateEmiPlugin.config(CDPAetherConfig::bulkEnchantingEnabled))
			return;
		RecipeManager manager = registry.getRecipeManager();

		CreateEmiCategory enchanting = CdpCompat.category("aether_fan_enchanting",
			CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), AetherBlocks.GOLDEN_AERCLOUD.get()));
		registry.addCategory(enchanting);
		registry.addWorkstation(enchanting, EmiStack.of(CdpCompat.fan("recipe.create_dragons_plus.aether_fan_enchanting.fan")));
		Component repairing = Component.translatable("recipe.create_dragons_plus.aether_fan_enchanting.repairing")
			.withStyle(ChatFormatting.GRAY);
		@SuppressWarnings("unchecked")
		RecipeType<AbstractAetherCookingRecipe> type = (RecipeType<AbstractAetherCookingRecipe>) (RecipeType<?>) AetherRecipeTypes.ENCHANTING.get();
		for (RecipeHolder<AbstractAetherCookingRecipe> h : manager.getAllRecipesFor(type)) {
			AbstractAetherCookingRecipe recipe = h.value();
			if (recipe.getIngredients().isEmpty())
				continue;
			boolean repair = recipe instanceof AltarRepairRecipe;
			ItemStack displayInput = displayInput(recipe, repair);
			EmiIngredient input = repair ? EmiStack.of(displayInput) : EmiIngredient.of(recipe.getIngredients().get(0));
			List<EmiStack> outputs = new ArrayList<>();
			for (ItemStack out : AetherCookingRecipeResults.getDisplayOutputs(recipe, displayInput))
				outputs.add(EmiStack.of(out));
			if (outputs.isEmpty())
				continue;
			FanEmiRecipe emi = new FanEmiRecipe(enchanting, CreateEmiPlugin.synthetic("aether_fan_enchanting", h.id()),
				true, CdpAetherCompat::aercloud, input, outputs, true);
			if (repair)
				emi.withSlotTooltip(repairing);
			registry.addRecipe(emi);
		}

		if (!CreateEmiPlugin.config(CDPAetherConfig::bulkMoaIncubationEnabled))
			return;
		CreateEmiCategory incubation = CdpCompat.category("aether_fan_incubation",
			CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), AetherBlocks.GOLDEN_AERCLOUD.get()));
		registry.addCategory(incubation);
		registry.addWorkstation(incubation, EmiStack.of(CdpCompat.fan("recipe.create_dragons_plus.aether_fan_incubation.fan")));
		for (RecipeHolder<IncubationRecipe> h : manager.getAllRecipesFor(AetherRecipeTypes.INCUBATION.get())) {
			IncubationRecipe recipe = h.value();
			ItemStack egg = AetherItems.MOA_SPAWN_EGG.get().getDefaultInstance();
			egg.set(DataComponents.CUSTOM_NAME, recipe.getEntity().getDescription());
			registry.addRecipe(new FanEmiRecipe(incubation, CreateEmiPlugin.synthetic("aether_fan_incubation", h.id()),
				true, CdpAetherCompat::aercloud, EmiIngredient.of(recipe.getIngredients().getFirst()),
				List.of(EmiStack.of(egg)), false));
		}
	}

	private static ItemStack displayInput(AbstractAetherCookingRecipe recipe, boolean repair) {
		var stacks = recipe.getIngredients().get(0).getItems();
		if (stacks.length == 0)
			return ItemStack.EMPTY;
		ItemStack input = stacks[0].copy();
		if (repair && input.isDamageableItem())
			input.setDamageValue(input.getMaxDamage() * 3 / 4);
		return input;
	}
}
