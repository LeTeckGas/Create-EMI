/*
 * Adapted from Create: Dragons Plus's JEI integration
 * (plus.dragons.createdragonsplus.integration.jei), Copyright (C) 2025 DragonsPlus.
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
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.foundation.item.ItemHelper;

import dev.createemi.CreateEmi;
import dev.createemi.emi.CreateEmiCategory;
import dev.createemi.emi.CreateEmiPlugin;
import dev.createemi.emi.recipe.BasinEmiRecipe;
import dev.createemi.emi.recipe.FanEmiRecipe;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.neoforge.NeoForgeEmiStack;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import plus.dragons.createdragonsplus.common.fluids.dye.DyeVariant;
import plus.dragons.createdragonsplus.common.fluids.dye.DyeVariantRegistry;
import plus.dragons.createdragonsplus.common.kinetics.fan.coloring.ColoringRecipe;
import plus.dragons.createdragonsplus.common.kinetics.fan.coloring.ColoringRecipeParams;
import plus.dragons.createdragonsplus.common.kinetics.fan.coloring.DyeFluidMixingRecipes;
import plus.dragons.createdragonsplus.common.kinetics.fan.ending.EndingRecipe;
import plus.dragons.createdragonsplus.common.kinetics.fan.freezing.FreezingRecipe;
import plus.dragons.createdragonsplus.common.kinetics.fan.sanding.SandingCatalysts;
import plus.dragons.createdragonsplus.common.kinetics.fan.sanding.SandingRecipe;
import plus.dragons.createdragonsplus.common.registry.CDPFluids;
import plus.dragons.createdragonsplus.common.registry.CDPItems;
import plus.dragons.createdragonsplus.common.registry.CDPRecipes;
import plus.dragons.createdragonsplus.config.CDPConfig;
import plus.dragons.createdragonsplus.integration.CDPIntegrationContributions;

/**
 * Create: Dragons Plus (modid {@code create_dragons_plus}). Only loaded when that mod is installed.
 * Port of CDP's CDPJeiPlugin and its fan / automated coloring categories.
 */
public final class CdpCompat {

	public static final String MOD_ID = "create_dragons_plus";

	private CdpCompat() {}

	private static boolean enabled(BooleanSupplier option) {
		return CreateEmiPlugin.config(option);
	}

	static Component title(String name) {
		return Component.translatable("recipe." + MOD_ID + "." + name);
	}

	static CreateEmiCategory category(String name, EmiRenderable icon) {
		return new CreateEmiCategory(CreateEmi.id(MOD_ID + "/" + name), title(name), icon);
	}

	/** Encased fan renamed like CDP's JEI catalyst ("Fan behind Liquid Dye" ...). */
	static ItemStack fan(String nameKey) {
		ItemStack fan = AllBlocks.ENCASED_FAN.asStack();
		fan.set(DataComponents.CUSTOM_NAME, Component.translatable(nameKey).withStyle(s -> s.withItalic(false)));
		return fan;
	}

	static void fanWorkstations(EmiRegistry registry, CreateEmiCategory category, String name) {
		for (Supplier<? extends ItemStack> catalyst : CDPIntegrationContributions.gatherFanCatalysts(fan("recipe." + MOD_ID + "." + name + ".fan")))
			registry.addWorkstation(category, EmiStack.of(catalyst.get()));
	}

	/** A propeller with a small, slowly cycling catalyst in the corner (port of CDP's FanProcessingIcon). */
	static EmiRenderable cyclingIcon(ItemStack main, Supplier<ItemStack> corner) {
		return (graphics, x, y, delta) -> {
			var ms = graphics.pose();
			ms.pushPose();
			ms.translate(x, y, 0);
			ms.pushPose();
			ms.translate(1, 1, 0);
			GuiGameElement.of(main).render(graphics);
			ms.popPose();
			ItemStack catalyst = corner.get();
			if (!catalyst.isEmpty()) {
				ms.pushPose();
				ms.translate(10, 10, 100);
				ms.scale(.5f, .5f, .5f);
				GuiGameElement.of(catalyst).render(graphics);
				ms.popPose();
			}
			ms.popPose();
		};
	}

	private static ItemStack[] dyeBuckets;

	private static ItemStack dyeBucketIcon() {
		if (dyeBuckets == null)
			dyeBuckets = DyeVariantRegistry.all().stream()
				.map(variant -> CDPFluids.DYES_BY_VARIANT.get(variant.id()))
				.filter(java.util.Objects::nonNull)
				.flatMap(entry -> entry.getBucket().stream())
				.map(ItemStack::new)
				.toArray(ItemStack[]::new);
		if (dyeBuckets.length == 0)
			return ItemStack.EMPTY;
		return dyeBuckets[(AnimationTickHolder.getTicks() / 20) % dyeBuckets.length];
	}

	private static BlockState[] sandingStates = new BlockState[0];
	private static HolderSet<Block> sandingBlocks;

	private static BlockState sandingCatalyst() {
		var tag = SandingCatalysts.findBlockTag();
		if (tag.isEmpty())
			return null;
		if (sandingBlocks != tag.get()) {
			sandingBlocks = tag.get();
			sandingStates = sandingBlocks.stream().map(Holder::value).map(Block::defaultBlockState).toArray(BlockState[]::new);
		}
		if (sandingStates.length == 0)
			return null;
		return sandingStates[(AnimationTickHolder.getTicks() / 20) % sandingStates.length];
	}

	private static ItemStack sandingIcon() {
		var quicksand = net.minecraft.core.registries.BuiltInRegistries.ITEM
			.getOptional(ResourceLocation.fromNamespaceAndPath("quicksand", "quicksand_bucket"));
		if (quicksand.isPresent())
			return quicksand.get().getDefaultInstance();
		BlockState state = sandingCatalyst();
		return state == null ? ItemStack.EMPTY : new ItemStack(state.getBlock());
	}

	public static void register(EmiRegistry registry) {
		RecipeManager manager = registry.getRecipeManager();
		Level level = Minecraft.getInstance().level;
		var recipes = CDPConfig.recipes();
		var features = CDPConfig.features();

		List<RecipeHolder<ColoringRecipe>> coloring = level == null ? List.of() : coloringRecipes(manager, level);

		if (enabled(() -> recipes.enableBulkColoring.get())) {
			CreateEmiCategory category = category("fan_coloring", cyclingIcon(AllItems.PROPELLER.asStack(), CdpCompat::dyeBucketIcon));
			registry.addCategory(category);
			fanWorkstations(registry, category, "fan_coloring");
			for (RecipeHolder<ColoringRecipe> h : coloring) {
				var dyeFluid = CDPFluids.DYES_BY_VARIANT.get(h.value().getColor());
				Consumer<GuiGraphics> attached = g -> {
					if (dyeFluid != null)
						FanEmiRecipe.renderAttached(g, GuiGameElement.of((Fluid) dyeFluid.getSource()));
				};
				FanEmiRecipe recipe = new FanEmiRecipe(category, true, attached, h);
				addDyeCatalysts(recipe.getCatalysts(), h.value().getColor(), true);
				registry.addRecipe(recipe);
			}
		}

		if (enabled(() -> features.dyeFluids.get())) {
			CreateEmiCategory category = category("automated_coloring",
				cyclingIcon(AllBlocks.MECHANICAL_MIXER.asStack(), CdpCompat::dyeBucketIcon));
			registry.addCategory(category);
			registry.addWorkstation(category, EmiStack.of(AllBlocks.MECHANICAL_MIXER.get()));
			registry.addWorkstation(category, EmiStack.of(AllBlocks.BASIN.get()));
			for (RecipeHolder<ColoringRecipe> h : coloring) {
				DyeFluidMixingRecipes.createJeiRecipe(h).ifPresent(basin -> {
					BasinEmiRecipe recipe = new BasinEmiRecipe(category, BasinEmiRecipe.Type.AUTO_SHAPELESS,
						new RecipeHolder<>(CreateEmiPlugin.synthetic("automated_coloring", basin.id()), basin.value()));
					DyeFluidMixingRecipes.getJeiRecipeColor(basin.value())
						.ifPresent(color -> addDyeCatalysts(recipe.getCatalysts(), color, false));
					registry.addRecipe(recipe);
				});
			}
		}

		if (enabled(() -> recipes.enableBulkFreezing.get())) {
			CreateEmiCategory category = category("fan_freezing",
				CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), Items.POWDER_SNOW_BUCKET));
			registry.addCategory(category);
			fanWorkstations(registry, category, "fan_freezing");
			List<RecipeHolder<FreezingRecipe>> list = new ArrayList<>(manager.getAllRecipesFor(CDPRecipes.FREEZING.getType()));
			CDPIntegrationContributions.gatherFreezingJeiRecipes(manager, list);
			for (var h : list)
				registry.addRecipe(new FanEmiRecipe(category, false,
					g -> FanEmiRecipe.renderAttached(g, GuiGameElement.of(Blocks.POWDER_SNOW.defaultBlockState())), h));
		}

		boolean sandingHandled = !CDPIntegrationContributions.sandingCatalystTags().isEmpty()
			|| SandingCatalysts.findBlockTag().map(t -> t.size() > 0).orElse(false);
		if (enabled(() -> recipes.enableBulkSanding.get()) && sandingHandled) {
			CreateEmiCategory category = category("fan_sanding", cyclingIcon(AllItems.PROPELLER.asStack(), CdpCompat::sandingIcon));
			registry.addCategory(category);
			fanWorkstations(registry, category, "fan_sanding");
			List<RecipeHolder<SandingRecipe>> list = new ArrayList<>(manager.getAllRecipesFor(CDPRecipes.SANDING.getType()));
			for (RecipeHolder<SandPaperPolishingRecipe> h : manager.getAllRecipesFor(
				AllRecipeTypes.SANDPAPER_POLISHING.<net.minecraft.world.item.crafting.SingleRecipeInput, SandPaperPolishingRecipe>getType()))
				if (AllRecipeTypes.CAN_BE_AUTOMATED.test(h)) {
					var converted = SandingRecipe.convertSandPaperPolishing(h);
					list.add(new RecipeHolder<>(CreateEmiPlugin.synthetic("fan_sanding", converted.id()), converted.value()));
				}
			CDPIntegrationContributions.gatherSandingJeiRecipes(manager, list);
			for (var h : list)
				registry.addRecipe(new FanEmiRecipe(category, false, g -> {
					BlockState state = sandingCatalyst();
					if (state != null)
						FanEmiRecipe.renderAttached(g, GuiGameElement.of(state));
				}, h));
		}

		if (enabled(() -> recipes.enableBulkEnding.get())) {
			CreateEmiCategory category = category("fan_ending",
				CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), Items.DRAGON_BREATH));
			registry.addCategory(category);
			fanWorkstations(registry, category, "fan_ending");
			List<RecipeHolder<EndingRecipe>> list = new ArrayList<>(manager.getAllRecipesFor(CDPRecipes.ENDING.getType()));
			CDPIntegrationContributions.gatherEndingJeiRecipes(manager, list);
			SkullBlockEntity dragonHead = new SkullBlockEntity(BlockPos.ZERO, Blocks.DRAGON_HEAD.defaultBlockState());
			for (var h : list)
				registry.addRecipe(new FanEmiRecipe(category, true,
					g -> FanEmiRecipe.renderAttached(g, GuiGameElement.of(dragonHead).rotateBlock(0, 180, 0)), h));
		}
	}

	/** Dye fluid, dye bucket and dye items, so looking up the uses of a dye finds the coloring recipes. */
	private static void addDyeCatalysts(List<EmiIngredient> catalysts, ResourceLocation color, boolean withFluid) {
		if (withFluid) {
			var dyeFluid = CDPFluids.DYES_BY_VARIANT.get(color);
			if (dyeFluid != null) {
				catalysts.add(NeoForgeEmiStack.of(new FluidStack((Fluid) dyeFluid.getSource(), 1000)));
				dyeFluid.getBucket().ifPresent(bucket -> catalysts.add(EmiStack.of(bucket)));
			}
		}
		DyeVariantRegistry.get(color).ifPresent(variant -> {
			Ingredient dyes = Ingredient.of(variant.dyeItemTag());
			if (!dyes.hasNoItems())
				catalysts.add(EmiIngredient.of(dyes));
		});
	}

	// ---- port of FanColoringCategory#getAllRecipes ----

	private static List<RecipeHolder<ColoringRecipe>> coloringRecipes(RecipeManager manager, Level level) {
		var recipes = new ArrayList<>(manager.getAllRecipesFor(CDPRecipes.COLORING.getType()));
		CDPIntegrationContributions.gatherColoringJeiRecipes(manager, recipes);
		for (var holder : manager.getAllRecipesFor(RecipeType.CRAFTING)) {
			var crafting = holder.value();
			if (crafting.isSpecial())
				continue;
			var ingredients = crafting.getIngredients();
			var result = crafting.getResultItem(level.registryAccess());
			ResourceLocation id = CreateEmiPlugin.synthetic("fan_coloring", holder.id());
			if (crafting.canCraftInDimensions(2, 1) && ingredients.size() == 2 && result.getCount() == 1) {
				for (var variant : DyeVariantRegistry.all())
					convert2x1(id.withSuffix("/" + variant.id().getPath()), variant, ingredients, result).ifPresent(recipes::add);
			} else if (crafting.canCraftInDimensions(3, 3) && ingredients.size() == 9 && result.getCount() == 8) {
				for (var variant : DyeVariantRegistry.all())
					convert3x3(id.withSuffix("/" + variant.id().getPath()), variant, ingredients, result).ifPresent(recipes::add);
			}
		}
		recipes.removeIf(holder -> !CDPFluids.DYES_BY_VARIANT.containsKey(holder.value().getColor()));
		recipes.sort(Comparator
			.<RecipeHolder<ColoringRecipe>>comparingInt(holder -> DyeVariantRegistry.creativeModeTabIndex(holder.value().getColor()))
			.thenComparing(RecipeHolder::id));
		return recipes;
	}

	private static Ingredient withoutNotApplicable(Ingredient ingredient) {
		if (Arrays.stream(ingredient.getItems()).noneMatch(i -> i.is(CDPItems.MOD_TAGS.notApplicableColoring)))
			return ingredient;
		var filtered = Arrays.stream(ingredient.getItems()).filter(i -> !i.is(CDPItems.MOD_TAGS.notApplicableColoring)).toList();
		return filtered.isEmpty() ? null : Ingredient.of(filtered.stream());
	}

	private static Optional<RecipeHolder<ColoringRecipe>> convert2x1(ResourceLocation id, DyeVariant variant,
		List<Ingredient> ingredients, ItemStack result) {
		var dye = variant.dyeItemStack();
		if (dye.isEmpty() || result.is(dye.getItem()))
			return Optional.empty();
		int dyePos;
		if (ingredients.get(0).test(dye))
			dyePos = 0;
		else if (ingredients.get(1).test(dye))
			dyePos = 1;
		else
			return Optional.empty();
		Ingredient in = withoutNotApplicable(ingredients.get(dyePos == 0 ? 1 : 0));
		if (in == null)
			return Optional.empty();
		var recipe = ColoringRecipe.builder(id, variant.id())
			.require(in)
			.output(result)
			.dyeFluidAmount(ColoringRecipeParams.DYE_ITEM_FLUID_AMOUNT)
			.build();
		return Optional.of(new RecipeHolder<>(id, recipe));
	}

	private static Optional<RecipeHolder<ColoringRecipe>> convert3x3(ResourceLocation id, DyeVariant variant,
		List<Ingredient> ingredients, ItemStack result) {
		var dye = variant.dyeItemStack();
		if (dye.isEmpty() || result.is(dye.getItem()))
			return Optional.empty();
		Ingredient dyeable = null;
		boolean hasDye = false;
		for (var ingredient : ingredients) {
			if (ingredient.hasNoItems()) {
				return Optional.empty();
			} else if (ingredient.test(dye)) {
				if (hasDye)
					return Optional.empty();
				hasDye = true;
			} else if (dyeable == null) {
				dyeable = ingredient;
			} else if (!ItemHelper.matchIngredients(dyeable, ingredient)) {
				return Optional.empty();
			}
		}
		if (!hasDye || dyeable == null)
			return Optional.empty();
		Ingredient in = withoutNotApplicable(dyeable);
		if (in == null)
			return Optional.empty();
		var recipe = ColoringRecipe.builder(id, variant.id())
			.require(in)
			.output(result.copyWithCount(1))
			.dyeFluidAmount(ColoringRecipeParams.DEFAULT_DYE_FLUID_AMOUNT)
			.build();
		return Optional.of(new RecipeHolder<>(id, recipe));
	}
}
