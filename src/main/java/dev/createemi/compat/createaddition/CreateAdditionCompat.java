package dev.createemi.compat.createaddition;

import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.index.CARecipes;
import com.mrh0.createaddition.recipe.charging.ChargingRecipe;
import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipe;
import com.mrh0.createaddition.recipe.rolling.RollingRecipe;
import com.simibubi.create.AllBlocks;

import dev.createemi.api.AssemblySteps;
import dev.createemi.emi.CreateEmiCategory;
import dev.createemi.emi.CreateEmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;

/** Create Crafts &amp; Additions (modid {@code createaddition}). Only loaded when that mod is installed. */
public final class CreateAdditionCompat {

	public static final String MOD_ID = "createaddition";

	private CreateAdditionCompat() {}

	public static void registerSteps() {
		AssemblySteps.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, "charging"), CreateAdditionSteps.Charging::new);
		AssemblySteps.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, "rolling"), CreateAdditionSteps.Rolling::new);
	}

	public static void register(EmiRegistry registry) {
		CreateEmiCategory charging = CreateEmiCategory.addon(MOD_ID, "charging",
			CreateEmiCategory.itemIcon(CABlocks.TESLA_COIL.get()));
		CreateEmiCategory rolling = CreateEmiCategory.addon(MOD_ID, "rolling",
			CreateEmiCategory.itemIcon(CABlocks.ROLLING_MILL.get()));
		CreateEmiCategory liquidBurning = CreateEmiCategory.addon(MOD_ID, "liquid_burning",
			CreateEmiCategory.itemIcon(AllBlocks.BLAZE_BURNER.get()));

		registry.addCategory(charging);
		registry.addCategory(rolling);
		registry.addCategory(liquidBurning);
		registry.addWorkstation(charging, EmiStack.of(CABlocks.TESLA_COIL.get()));
		registry.addWorkstation(rolling, EmiStack.of(CABlocks.ROLLING_MILL.get()));
		registry.addWorkstation(liquidBurning, EmiStack.of(AllBlocks.BLAZE_BURNER.get()));
		registry.addWorkstation(CreateEmiPlugin.SANDPAPER_POLISHING, EmiStack.of(CAItems.DIAMOND_GRIT_SANDPAPER.get()));

		RecipeManager manager = registry.getRecipeManager();
		CreateEmiPlugin.forType(manager, CARecipes.CHARGING_TYPE.get(), ChargingRecipe.class,
			h -> registry.addRecipe(new ChargingEmiRecipe(charging, h)));
		CreateEmiPlugin.forType(manager, CARecipes.ROLLING_TYPE.get(), RollingRecipe.class,
			h -> registry.addRecipe(new RollingEmiRecipe(rolling, h)));
		CreateEmiPlugin.forType(manager, CARecipes.LIQUID_BURNING_TYPE.get(), LiquidBurningRecipe.class,
			h -> registry.addRecipe(new LiquidBurningEmiRecipe(liquidBurning, h)));
	}
}
