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
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockItem;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageStyles;
import com.simibubi.create.foundation.recipe.ItemCopyingRecipe.SupportsItemCopying;
import com.mojang.datafixers.util.Pair;

import dev.createemi.CreateEmi;
import dev.createemi.api.AssemblySteps;
import dev.createemi.emi.CreateEmiCategory;
import dev.createemi.emi.CreateEmiPlugin;
import dev.createemi.emi.recipe.ItemApplicationEmiRecipe;
import dev.createemi.emi.recipe.MysteryConversionEmiRecipe;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.neoforge.NeoForgeEmiStack;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import plus.dragons.createenchantmentindustry.common.fluids.printer.PrintingRecipe;
import plus.dragons.createenchantmentindustry.common.kinetics.grindstone.GrindingRecipe;
import plus.dragons.createenchantmentindustry.common.kinetics.grindstone.MechanicalGrindStoneItem;
import plus.dragons.createenchantmentindustry.common.processing.enchanter.CEIEnchantmentHelper;
import plus.dragons.createenchantmentindustry.common.registry.CEIBlocks;
import plus.dragons.createenchantmentindustry.common.registry.CEIDataMaps;
import plus.dragons.createenchantmentindustry.common.registry.CEIEnchantments;
import plus.dragons.createenchantmentindustry.common.registry.CEIFluids;
import plus.dragons.createenchantmentindustry.common.registry.CEIRecipes;
import plus.dragons.createenchantmentindustry.config.CEIConfig;
import plus.dragons.createenchantmentindustry.util.CEIDyeFluids;
import plus.dragons.createenchantmentindustry.util.CEIIntIntPair;

/**
 * Create: Enchantment Industry (modid {@code create_enchantment_industry}). Only loaded when that mod is installed.
 * Port of CEI's CEIJeiPlugin and its PrintingRecipeJEI implementations.
 */
public final class CeiCompat {

	public static final String MOD_ID = "create_enchantment_industry";

	private CeiCompat() {}

	private static Component lang(String key) {
		return Component.translatable(MOD_ID + "." + key);
	}

	private static Component gray(String key) {
		return lang(key).copy().withStyle(ChatFormatting.GRAY);
	}

	public static void registerSteps() {
		AssemblySteps.register(CEIRecipes.GRINDING.getId(), CeiSteps.Grinding::new);
		AssemblySteps.register(CEIRecipes.PRINTING.getId(), CeiSteps.Printing::new);
	}

	public static void register(EmiRegistry registry) {
		CreateEmiCategory printing = CreateEmiCategory.addon(MOD_ID, "printing", CreateEmiCategory.itemIcon(CEIBlocks.PRINTER.get()));
		CreateEmiCategory grinding = CreateEmiCategory.addon(MOD_ID, "grinding", CreateEmiCategory.itemIcon(CEIBlocks.GRINDSTONE_DRAIN.get()));
		registry.addCategory(printing);
		registry.addCategory(grinding);
		registry.addWorkstation(printing, EmiStack.of(CEIBlocks.PRINTER.get()));
		registry.addWorkstation(grinding, EmiStack.of(CEIBlocks.MECHANICAL_GRINDSTONE.get()));

		RecipeManager manager = registry.getRecipeManager();

		// grinding: own recipes plus sandpaper polishing done by the grindstone
		CreateEmiPlugin.safely("cei grinding", () -> {
			CreateEmiPlugin.forType(manager, CEIRecipes.GRINDING.getType(), GrindingRecipe.class,
				h -> registry.addRecipe(new GrindingEmiRecipe(grinding, h)));
			CreateEmiPlugin.forType(manager, AllRecipeTypes.SANDPAPER_POLISHING.getType(), SandPaperPolishingRecipe.class, h -> {
				@SuppressWarnings("unchecked")
				var polishing = (RecipeHolder<SandPaperPolishingRecipe>) h;
				GrindingRecipe.fromPolishing(polishing).ifPresent(g -> registry.addRecipe(new GrindingEmiRecipe(grinding,
					new RecipeHolder<>(CreateEmiPlugin.synthetic("cei_grinding", h.id()), g.value()))));
			});
		});

		CreateEmiPlugin.safely("cei printing", () -> {
			CreateEmiPlugin.forType(manager, CEIRecipes.PRINTING.getType(), PrintingRecipe.class, h -> {
				PrintingRecipe recipe = h.value();
				var fluid = recipe.getFluidIngredients().getFirst();
				registry.addRecipe(new PrintingEmiRecipe(printing, h.id(),
					EmiIngredient.of(recipe.getIngredients().get(0)),
					EmiIngredient.of(recipe.getIngredients().get(1)),
					EmiIngredient.of(java.util.Arrays.stream(fluid.getFluids()).map(NeoForgeEmiStack::of).toList()),
					EmiStack.of(recipe.getRollableResults().getFirst().getStack())));
			});
			registerBuiltinPrinting(registry, printing);
		});

		// extras CEI adds to Create's own categories
		CreateEmiPlugin.safely("cei extras", () -> {
			var grindstoneApplication = MechanicalGrindStoneItem.createRecipe();
			registry.addRecipe(new ItemApplicationEmiRecipe(CreateEmiPlugin.ITEM_APPLICATION,
				new RecipeHolder<>(CreateEmiPlugin.synthetic("cei", grindstoneApplication.id()), grindstoneApplication.value())));
			registry.addRecipe(new MysteryConversionEmiRecipe(CreateEmiPlugin.MYSTERY_CONVERSION,
				CreateEmi.id("/mystery_conversion/" + MOD_ID + "/super_experience_block"),
				AllBlocks.EXPERIENCE_BLOCK.asStack(), CEIBlocks.SUPER_EXPERIENCE_BLOCK.asStack()));
		});
	}

	private static boolean enabled(BooleanSupplier option) {
		return CreateEmiPlugin.config(option);
	}

	private static ResourceLocation id(String name) {
		return CreateEmi.id("/" + MOD_ID + "/printing/" + name);
	}

	private static EmiIngredient fluids(net.neoforged.neoforge.registries.datamaps.DataMapType<Fluid, Integer> map) {
		return PrintingEmiRecipe.fluids(CEIDataMaps.getSourceFluidEntries(map).toList());
	}

	private static EmiIngredient stacks(List<ItemStack> stacks) {
		return EmiIngredient.of(stacks.stream().map(EmiStack::of).toList());
	}

	private static void registerBuiltinPrinting(EmiRegistry registry, CreateEmiCategory printing) {
		var cfg = CEIConfig.fluids();
		List<ItemStack> boxes = PackageStyles.ALL_BOXES.stream().map(ItemStack::new).toList();

		if (enabled(() -> cfg.enablePackageAddressPrinting.get())) {
			List<ItemStack> addressed = new ArrayList<>();
			for (PackageItem item : PackageStyles.ALL_BOXES) {
				ItemStack stack = new ItemStack(item);
				stack.set(AllDataComponents.PACKAGE_ADDRESS, "New Address");
				addressed.add(stack);
			}
			registry.addRecipe(new PrintingEmiRecipe(printing, id("address"), stacks(boxes), stacks(addressed),
				fluids(CEIDataMaps.PRINTING_ADDRESS_INGREDIENT), stacks(addressed)));
		}

		if (enabled(() -> cfg.enablePackagePatternPrinting.get()))
			registry.addRecipe(new PrintingEmiRecipe(printing, id("pattern"), EmiStack.of(PackageStyles.getDefaultBox()),
				stacks(boxes), fluids(CEIDataMaps.PRINTING_PATTERN_INGREDIENT), stacks(boxes)));

		if (enabled(() -> cfg.enableCreateCopiableItemPrinting.get())) {
			List<ItemStack> copiable = new ArrayList<>();
			List<ItemStack> templates = new ArrayList<>();
			for (Item item : BuiltInRegistries.ITEM) {
				if (item instanceof ClipboardBlockItem) {
					ItemStack stack = new ItemStack(item);
					stack.set(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY.setType(ClipboardType.WRITTEN));
					templates.add(stack);
				} else if (item instanceof SupportsItemCopying) {
					templates.add(new ItemStack(item));
				}
				if (item instanceof SupportsItemCopying)
					copiable.add(new ItemStack(item));
			}
			List<ItemStack> base = new ArrayList<>(copiable);
			base.add(AllItems.EMPTY_SCHEMATIC.asStack());
			templates.add(AllItems.SCHEMATIC.asStack());
			copiable.add(AllItems.SCHEMATIC.asStack());
			registry.addRecipe(new PrintingEmiRecipe(printing, id("copy"), stacks(base), stacks(templates),
				fluids(CEIDataMaps.PRINTING_COPY_INGREDIENT), stacks(copiable),
				null, gray("recipe.printing.copy.template"), gray("recipe.printing.copy.template")));
		}

		if (enabled(() -> cfg.enableCustomNamePrinting.get())) {
			ItemStack template = new ItemStack(Items.NAME_TAG);
			template.set(DataComponents.CUSTOM_NAME, lang("recipe.printing.custom_name.template"));
			registry.addRecipe(new PrintingEmiRecipe(printing, id("custom_name"), EmiStack.of(Items.NAME_TAG),
				EmiStack.of(template), fluids(CEIDataMaps.PRINTING_CUSTOM_NAME_INGREDIENT), EmiStack.of(template),
				gray("recipe.printing.custom_name.base"), null, null));
		}

		if (enabled(() -> cfg.enableWrittenBookPrinting.get()))
			registry.addRecipe(new PrintingEmiRecipe(printing, id("written_book"), EmiStack.of(Items.BOOK),
				EmiStack.of(Items.WRITTEN_BOOK), fluids(CEIDataMaps.PRINTING_WRITTEN_BOOK_INGREDIENT), EmiStack.of(Items.WRITTEN_BOOK)));

		var level = Minecraft.getInstance().level;
		if (level == null)
			return;

		if (enabled(() -> cfg.enableBannerPatternPrinting.get())) {
			List<ItemStack> templates = new ArrayList<>();
			level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).listElements().forEach(pattern -> {
				ItemStack stack = new ItemStack(Items.WHITE_BANNER);
				stack.set(DataComponents.BANNER_PATTERNS, new BannerPatternLayers(
					List.of(new BannerPatternLayers.Layer(pattern, DyeColor.BLACK))));
				templates.add(stack);
			});
			List<Pair<Fluid, Integer>> dyes = CEIDataMaps.getSourceFluidEntries(CEIDataMaps.PRINTING_BANNER_PATTERN_INGREDIENT)
				.filter(p -> CEIDyeFluids.color(p.getFirst()).isPresent())
				.toList();
			registry.addRecipe(new PrintingEmiRecipe(printing, id("banner_pattern"), EmiIngredient.of(Ingredient.of(ItemTags.BANNERS)),
				stacks(templates), PrintingEmiRecipe.fluids(dyes), EmiStack.of(Items.WHITE_BANNER),
				gray("recipe.printing.banner_pattern.base"), gray("recipe.printing.banner_pattern.template"),
				gray("recipe.printing.banner_pattern.color_follow_dye")));
		}

		if (enabled(() -> cfg.enableEnchantedBookPrinting.get())) {
			double multiplier;
			try {
				multiplier = cfg.printingEnchantedBookCostMultiplier.get();
			} catch (RuntimeException e) {
				multiplier = 1; // server config not loaded (yet)
			}
			double costMultiplier = multiplier;
			List<Pair<Fluid, Integer>> units = CEIDataMaps.getSourceFluidEntries(CEIDataMaps.FLUID_UNIT_EXPERIENCE).toList();
			level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements()
				.filter(e -> !e.is(CEIEnchantments.MOD_TAGS.printingDeny))
				.forEach(enchantment -> IntStream.rangeClosed(enchantment.value().getMinLevel(), CEIEnchantmentHelper.maxLevel(enchantment))
					.forEach(lvl -> addEnchantedBook(registry, printing, enchantment, lvl, costMultiplier, units)));
		}
	}

	private static void addEnchantedBook(EmiRegistry registry, CreateEmiCategory printing, Holder.Reference<Enchantment> enchantment,
		int level, double multiplier, List<Pair<Fluid, Integer>> units) {
		ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, level));
		Optional<CEIIntIntPair> custom = Optional.empty();
		var customCost = enchantment.getData(CEIDataMaps.PRINTING_ENCHANTED_BOOK_COST);
		if (customCost != null)
			custom = customCost.stream().filter(pair -> pair.level() == level).findFirst();
		int cost = (int) (custom.map(CEIIntIntPair::value)
			.orElseGet(() -> CEIEnchantmentHelper.getEnchantmentCost(enchantment, level)) * multiplier);

		List<EmiStack> fluids = new ArrayList<>();
		fluids.add(NeoForgeEmiStack.of(new FluidStack(CEIFluids.EXPERIENCE.get(), cost)));
		for (Pair<Fluid, Integer> unit : units)
			fluids.add(NeoForgeEmiStack.of(new FluidStack(unit.getFirst(), (int) Math.min(Integer.MAX_VALUE, (long) unit.getSecond() * cost))));

		ResourceLocation key = enchantment.key().location();
		registry.addRecipe(new PrintingEmiRecipe(printing,
			id("enchanted_book/" + key.getNamespace() + "/" + key.getPath() + "/" + level),
			EmiStack.of(Items.BOOK), EmiStack.of(book), EmiIngredient.of(fluids), EmiStack.of(book)));
	}
}
