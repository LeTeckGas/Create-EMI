package dev.createemi.emi;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.item.ItemHelper;

import dev.createemi.emi.recipe.DrainingEmiRecipe;
import dev.createemi.emi.recipe.SpoutFillingEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Generates spout filling and item drain recipes for every fluid container (buckets, bottles,
 * potions, tanks from other mods ...). Port of Create's SpoutCategory / ItemDrainCategory
 * recipe generation, using the item and fluid registries instead of JEI's ingredient list.
 */
public final class FluidContainerRecipes {

	private FluidContainerRecipes() {}

	public static void generate(EmiRecipeCategory filling, EmiRecipeCategory draining, Consumer<EmiRecipe> consumer) {
		List<ItemStack> stacks = allItemStacks();
		List<FluidStack> fluids = allFluids();

		Set<ResourceLocation> ids = new HashSet<>();
		for (ItemStack stack : stacks) {
			try {
				fill(filling, stack, fluids, ids, consumer);
			} catch (RuntimeException ignored) {
				// some modded containers throw for unusual fluids; skip them
			}
			try {
				drain(draining, stack, ids, consumer);
			} catch (RuntimeException ignored) {
			}
		}
	}

	private static void fill(EmiRecipeCategory category, ItemStack stack, List<FluidStack> fluids,
		Set<ResourceLocation> ids, Consumer<EmiRecipe> consumer) {
		if (PotionFluidHandler.isPotionItem(stack)) {
			FluidStack fluid = PotionFluidHandler.getFluidFromPotionItem(stack);
			ResourceLocation id = uniqueId(ids, "/fill_potion/" + path(stack));
			SizedFluidIngredient ingredient = new SizedFluidIngredient(
				DataComponentFluidIngredient.of(false, fluid), fluid.getAmount());
			FillingRecipe recipe = new StandardProcessingRecipe.Builder<>(FillingRecipe::new, id)
				.withItemIngredients(Ingredient.of(Items.GLASS_BOTTLE))
				.withFluidIngredients(ingredient)
				.withSingleItemOutput(stack)
				.build();
			consumer.accept(new SpoutFillingEmiRecipe(category, id, recipe));
			return;
		}

		IFluidHandlerItem capability = stack.getCapability(Capabilities.FluidHandler.ITEM);
		if (capability == null)
			return;

		int tanks = capability.getTanks();
		FluidStack existing = tanks == 1 ? capability.getFluidInTank(0) : FluidStack.EMPTY;

		for (FluidStack fluidStack : fluids) {
			if (tanks == 1 && !existing.isEmpty() && !FluidStack.isSameFluidSameComponents(existing, fluidStack))
				continue;

			ItemStack copy = stack.copy();
			IFluidHandlerItem handler = copy.getCapability(Capabilities.FluidHandler.ITEM);
			if (handler == null || !GenericItemFilling.isFluidHandlerValid(copy, handler))
				continue;
			FluidStack toFill = fluidStack.copy();
			toFill.setAmount(1000);
			handler.fill(toFill, FluidAction.EXECUTE);
			ItemStack container = handler.getContainer();
			if (container.isEmpty() || ItemHelper.sameItem(container, copy))
				continue;

			ResourceLocation id = uniqueId(ids, "/fill/" + path(stack) + "/" + path(toFill.getFluid()));
			SizedFluidIngredient ingredient = new SizedFluidIngredient(
				DataComponentFluidIngredient.of(false, toFill), toFill.getAmount());
			FillingRecipe recipe = new StandardProcessingRecipe.Builder<>(FillingRecipe::new, id)
				.withItemIngredients(Ingredient.of(stack))
				.withFluidIngredients(ingredient)
				.withSingleItemOutput(container)
				.build();
			consumer.accept(new SpoutFillingEmiRecipe(category, id, recipe));
		}
	}

	private static void drain(EmiRecipeCategory category, ItemStack stack, Set<ResourceLocation> ids,
		Consumer<EmiRecipe> consumer) {
		if (PotionFluidHandler.isPotionItem(stack)) {
			FluidStack fluid = PotionFluidHandler.getFluidFromPotionItem(stack);
			ResourceLocation id = uniqueId(ids, "/empty_potion/" + path(stack));
			EmptyingRecipe recipe = new StandardProcessingRecipe.Builder<>(EmptyingRecipe::new, id)
				.withItemIngredients(Ingredient.of(stack))
				.withFluidOutputs(fluid)
				.withSingleItemOutput(new ItemStack(Items.GLASS_BOTTLE))
				.build();
			consumer.accept(new DrainingEmiRecipe(category, id, recipe));
			return;
		}

		IFluidHandlerItem capability = stack.getCapability(Capabilities.FluidHandler.ITEM);
		if (capability == null)
			return;

		ItemStack copy = stack.copy();
		capability = copy.getCapability(Capabilities.FluidHandler.ITEM);
		if (capability == null)
			return;
		FluidStack extracted = capability.drain(1000, FluidAction.EXECUTE);
		ItemStack result = capability.getContainer();
		if (extracted.isEmpty() || result.isEmpty())
			return;

		ResourceLocation id = uniqueId(ids, "/empty/" + path(stack) + "/" + path(extracted.getFluid()));
		EmptyingRecipe recipe = new StandardProcessingRecipe.Builder<>(EmptyingRecipe::new, id)
			.withItemIngredients(Ingredient.of(stack))
			.withFluidOutputs(extracted)
			.withSingleItemOutput(result)
			.build();
		consumer.accept(new DrainingEmiRecipe(category, id, recipe));
	}

	private static List<ItemStack> allItemStacks() {
		List<ItemStack> stacks = new ArrayList<>();
		for (Item item : BuiltInRegistries.ITEM) {
			if (item == Items.AIR || item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION)
				continue;
			stacks.add(item.getDefaultInstance());
		}
		// every potion as regular / splash / lingering bottle
		for (Item bottle : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION))
			for (Holder<Potion> potion : BuiltInRegistries.POTION.holders().toList())
				stacks.add(PotionContents.createItemStack(bottle, potion));
		return stacks;
	}

	private static List<FluidStack> allFluids() {
		List<FluidStack> fluids = new ArrayList<>();
		for (Fluid fluid : BuiltInRegistries.FLUID) {
			if (fluid == Fluids.EMPTY || !fluid.isSource(fluid.defaultFluidState()))
				continue;
			fluids.add(new FluidStack(fluid, 1000));
		}
		return fluids;
	}

	private static String path(ItemStack stack) {
		ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
		String base = key.getNamespace() + "/" + key.getPath();
		PotionContents potion = stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
		if (potion != null && potion.potion().isPresent())
			base += "/" + potion.potion().get().unwrapKey().map(k -> k.location().getPath()).orElse("custom");
		return base;
	}

	private static String path(Fluid fluid) {
		ResourceLocation key = BuiltInRegistries.FLUID.getKey(fluid);
		return key.getNamespace() + "/" + key.getPath();
	}

	private static ResourceLocation uniqueId(Set<ResourceLocation> used, String path) {
		String clean = path.replaceAll("[^a-z0-9/._-]", "_");
		ResourceLocation id = dev.createemi.CreateEmi.id(clean);
		int i = 1;
		while (!used.add(id))
			id = dev.createemi.CreateEmi.id(clean + "_" + i++);
		return id;
	}
}
