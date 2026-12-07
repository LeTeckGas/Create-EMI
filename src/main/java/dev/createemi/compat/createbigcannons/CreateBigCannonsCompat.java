package dev.createemi.compat.createbigcannons;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.basin.BasinRecipe;

import dev.createemi.CreateEmi;
import dev.createemi.emi.CreateEmiCategory;
import dev.createemi.emi.CreateEmiPlugin;
import dev.createemi.emi.EmiCrafting;
import dev.createemi.emi.recipe.DeployingEmiRecipe;
import dev.createemi.emi.recipe.FanEmiRecipe;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import rbasamoyai.createbigcannons.compat.common_jei.IncompleteCannonBlockRecipe;
import rbasamoyai.createbigcannons.compat.common_jei.MunitionAssemblyRecipes;
import rbasamoyai.createbigcannons.crafting.BlockRecipe;
import rbasamoyai.createbigcannons.crafting.BlockRecipeType;
import rbasamoyai.createbigcannons.crafting.BlockRecipesManager;
import rbasamoyai.createbigcannons.crafting.boring.DrillBoringBlockRecipe;
import rbasamoyai.createbigcannons.crafting.builtup.BuiltUpHeatingRecipe;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastingRecipe;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCRecipeTypes;

/** Create Big Cannons (modid {@code createbigcannons}). Only loaded when that mod is installed. */
public final class CreateBigCannonsCompat {

	public static final String MOD_ID = "createbigcannons";

	private CreateBigCannonsCompat() {}

	private static CreateEmiCategory category(String name, net.minecraft.world.level.ItemLike icon) {
		return new CreateEmiCategory(CreateEmi.id(MOD_ID + "/" + name),
			Component.translatable("recipe." + MOD_ID + "." + name), CreateEmiCategory.itemIcon(icon));
	}

	public static void register(EmiRegistry registry) {
		CreateEmiCategory melting = new CreateEmiCategory(CreateEmi.id(MOD_ID + "/melting"),
			Component.translatable("recipe." + MOD_ID + ".melting"),
			CreateEmiCategory.doubleItemIcon(AllBlocks.BASIN.get(), CBCBlocks.BASIN_FOUNDRY_LID.get()));
		CreateEmiCategory casting = category("cannon_casting", CBCBlocks.CASTING_SAND.get());
		CreateEmiCategory builtUp = category("built_up_heating", CBCBlocks.CANNON_BUILDER.get());
		CreateEmiCategory boring = category("drill_boring", CBCBlocks.CANNON_DRILL.get());
		CreateEmiCategory incomplete = category("incomplete_cannon_blocks", CBCBlocks.INCOMPLETE_CAST_IRON_SLIDING_BREECH.get());

		for (CreateEmiCategory c : List.of(melting, casting, builtUp, boring, incomplete))
			registry.addCategory(c);
		registry.addWorkstation(melting, EmiStack.of(CBCBlocks.BASIN_FOUNDRY_LID.get()));
		registry.addWorkstation(melting, EmiStack.of(AllBlocks.BASIN.get()));
		registry.addWorkstation(casting, EmiStack.of(CBCBlocks.CASTING_SAND.get()));
		registry.addWorkstation(builtUp, EmiStack.of(CBCBlocks.CANNON_BUILDER.get()));
		registry.addWorkstation(builtUp, EmiStack.of(FanEmiRecipe.Type.BLASTING.fanStack()));
		registry.addWorkstation(boring, EmiStack.of(CBCBlocks.CANNON_DRILL.get()));
		registry.addWorkstation(boring, EmiStack.of(AllBlocks.MECHANICAL_BEARING.get()));
		registry.addWorkstation(boring, EmiStack.of(AllBlocks.WINDMILL_BEARING.get()));

		CreateEmiPlugin.safely("createbigcannons melting", () -> CreateEmiPlugin.forType(registry.getRecipeManager(),
			CBCRecipeTypes.MELTING.getType(), BasinRecipe.class, h -> registry.addRecipe(new MeltingEmiRecipe(melting, h))));

		// in-world block recipes come from CBC's own (client-synced) manager and have no ids
		Set<ResourceLocation> usedIds = new HashSet<>();
		CreateEmiPlugin.safely("createbigcannons cannon casting", () -> blockRecipes(registry, usedIds, BlockRecipeType.CANNON_CASTING,
			"cannon_casting", (r, id) -> new CannonCastingEmiRecipe(casting, id, (CannonCastingRecipe) r)));
		CreateEmiPlugin.safely("createbigcannons built-up heating", () -> blockRecipes(registry, usedIds, BlockRecipeType.BUILT_UP_HEATING,
			"built_up_heating", (r, id) -> new BuiltUpHeatingEmiRecipe(builtUp, id, (BuiltUpHeatingRecipe) r)));
		CreateEmiPlugin.safely("createbigcannons drill boring", () -> blockRecipes(registry, usedIds, BlockRecipeType.DRILL_BORING,
			"drill_boring", (r, id) -> new DrillBoringEmiRecipe(boring, id, (DrillBoringBlockRecipe) r)));
		CreateEmiPlugin.safely("createbigcannons incomplete cannon blocks", () -> {
			for (IncompleteCannonBlockRecipe r : IncompleteCannonBlockRecipe.makeAllIncompleteRecipes())
				registry.addRecipe(new IncompleteCannonBlockEmiRecipe(incomplete,
					uniqueId(usedIds, "incomplete_cannon_blocks", r.getResultBlock()), r));
		});

		CreateEmiPlugin.safely("createbigcannons munition assembly", () -> registerMunitions(registry));
	}

	private static void blockRecipes(EmiRegistry registry, Set<ResourceLocation> usedIds, BlockRecipeType<?> type,
		String name, BiFunction<BlockRecipe, ResourceLocation, CbcBlockEmiRecipe> factory) {
		for (BlockRecipe recipe : BlockRecipesManager.getRecipesOfType(type))
			registry.addRecipe(factory.apply(recipe, uniqueId(usedIds, name, recipe.getResultBlock())));
	}

	private static ResourceLocation uniqueId(Set<ResourceLocation> used, String name, Block result) {
		ResourceLocation block = BuiltInRegistries.BLOCK.getKey(result);
		ResourceLocation base = CreateEmiPlugin.synthetic(MOD_ID + "/" + name, block);
		ResourceLocation id = base;
		for (int i = 2; !used.add(id); i++)
			id = base.withSuffix("/" + i);
		return id;
	}

	/** Munition assembly: CBC generates these crafting and deploying recipes only for recipe viewers. */
	private static void registerMunitions(EmiRegistry registry) {
		List<RecipeHolder<CraftingRecipe>> crafting = new ArrayList<>();
		crafting.addAll(MunitionAssemblyRecipes.getFuzingRecipes());
		crafting.addAll(MunitionAssemblyRecipes.getAutocannonRoundRecipes());
		crafting.addAll(MunitionAssemblyRecipes.getBigCartridgeFillingRecipe());
		crafting.addAll(MunitionAssemblyRecipes.getTracerRecipes());
		crafting.addAll(MunitionAssemblyRecipes.getFuzeRemovalRecipes());
		crafting.addAll(MunitionAssemblyRecipes.getTracerRemovalRecipes());
		Set<ResourceLocation> seen = new HashSet<>();
		for (RecipeHolder<CraftingRecipe> h : crafting)
			if (seen.add(h.id()))
				registry.addRecipe(EmiCrafting.of(h.value(), CreateEmiPlugin.synthetic("crafting", h.id())));

		List<RecipeHolder<? extends com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe>> deploying = new ArrayList<>();
		deploying.addAll(MunitionAssemblyRecipes.getFuzingDeployerRecipes());
		deploying.addAll(MunitionAssemblyRecipes.getAutocannonRoundDeployerRecipes());
		deploying.addAll(MunitionAssemblyRecipes.getBigCartridgeDeployerRecipe());
		deploying.addAll(MunitionAssemblyRecipes.getTracerDeployerRecipes());
		for (var h : deploying) {
			ResourceLocation id = CreateEmiPlugin.synthetic("deploying", h.id());
			if (seen.add(id))
				registry.addRecipe(new DeployingEmiRecipe(CreateEmiPlugin.DEPLOYING, new RecipeHolder<>(id, h.value())));
		}
	}
}
