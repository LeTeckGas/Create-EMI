package dev.createemi.emi;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.fluids.potion.PotionMixingRecipes;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import com.simibubi.create.content.kinetics.crusher.AbstractCrushingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.data.recipe.LogStrippingFakeRecipes;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import dev.createemi.CreateEmi;
import dev.createemi.compat.AddonCompat;
import dev.createemi.emi.recipe.BasinEmiRecipe;
import dev.createemi.emi.recipe.BlockCuttingEmiRecipe;
import dev.createemi.emi.recipe.CrushingEmiRecipe;
import dev.createemi.emi.recipe.DeployingEmiRecipe;
import dev.createemi.emi.recipe.DrainingEmiRecipe;
import dev.createemi.emi.recipe.FanEmiRecipe;
import dev.createemi.emi.recipe.ItemApplicationEmiRecipe;
import dev.createemi.emi.recipe.MechanicalCraftingEmiRecipe;
import dev.createemi.emi.recipe.MillingEmiRecipe;
import dev.createemi.emi.recipe.MysteryConversionEmiRecipe;
import dev.createemi.emi.recipe.PolishingEmiRecipe;
import dev.createemi.emi.recipe.PressingEmiRecipe;
import dev.createemi.emi.recipe.SawingEmiRecipe;
import dev.createemi.emi.recipe.SequencedAssemblyEmiRecipe;
import dev.createemi.emi.recipe.SpoutFillingEmiRecipe;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;

@EmiEntrypoint
public class CreateEmiPlugin implements EmiPlugin {

	private static final Logger LOGGER = LogUtils.getLogger();

	// ---- categories (names come from Create's lang file: create.recipe.<name>) ----

	public static final CreateEmiCategory MILLING = new CreateEmiCategory("milling",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MILLSTONE.get(), AllItems.WHEAT_FLOUR.get()));
	public static final CreateEmiCategory CRUSHING = new CreateEmiCategory("crushing",
		CreateEmiCategory.doubleItemIcon(AllBlocks.CRUSHING_WHEEL.get(), AllItems.CRUSHED_GOLD.get()));
	public static final CreateEmiCategory PRESSING = new CreateEmiCategory("pressing",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MECHANICAL_PRESS.get(), AllItems.IRON_SHEET.get()));
	public static final CreateEmiCategory FAN_WASHING = new CreateEmiCategory("fan_washing",
		CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), Items.WATER_BUCKET));
	public static final CreateEmiCategory FAN_SMOKING = new CreateEmiCategory("fan_smoking",
		CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), Items.CAMPFIRE));
	public static final CreateEmiCategory FAN_BLASTING = new CreateEmiCategory("fan_blasting",
		CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), Items.LAVA_BUCKET));
	public static final CreateEmiCategory FAN_HAUNTING = new CreateEmiCategory("fan_haunting",
		CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), Items.SOUL_CAMPFIRE));
	public static final CreateEmiCategory MIXING = new CreateEmiCategory("mixing",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MECHANICAL_MIXER.get(), AllBlocks.BASIN.get()));
	public static final CreateEmiCategory AUTOMATIC_SHAPELESS = new CreateEmiCategory("automatic_shapeless",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MECHANICAL_MIXER.get(), Items.CRAFTING_TABLE));
	public static final CreateEmiCategory AUTOMATIC_BREWING = new CreateEmiCategory("automatic_brewing",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MECHANICAL_MIXER.get(), Blocks.BREWING_STAND));
	public static final CreateEmiCategory PACKING = new CreateEmiCategory("packing",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MECHANICAL_PRESS.get(), AllBlocks.BASIN.get()));
	public static final CreateEmiCategory AUTOMATIC_PACKING = new CreateEmiCategory("automatic_packing",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MECHANICAL_PRESS.get(), Blocks.CRAFTING_TABLE));
	public static final CreateEmiCategory SAWING = new CreateEmiCategory("sawing",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MECHANICAL_SAW.get(), Items.OAK_LOG));
	public static final CreateEmiCategory BLOCK_CUTTING = new CreateEmiCategory("block_cutting",
		CreateEmiCategory.doubleItemIcon(AllBlocks.MECHANICAL_SAW.get(), Items.STONE_BRICK_STAIRS));
	public static final CreateEmiCategory SANDPAPER_POLISHING = new CreateEmiCategory("sandpaper_polishing",
		CreateEmiCategory.itemIcon(AllItems.SAND_PAPER.get()));
	public static final CreateEmiCategory ITEM_APPLICATION = new CreateEmiCategory("item_application",
		CreateEmiCategory.itemIcon(AllItems.BRASS_HAND.get()));
	public static final CreateEmiCategory DEPLOYING = new CreateEmiCategory("deploying",
		CreateEmiCategory.itemIcon(AllBlocks.DEPLOYER.get()));
	public static final CreateEmiCategory SPOUT_FILLING = new CreateEmiCategory("spout_filling",
		CreateEmiCategory.doubleItemIcon(AllBlocks.SPOUT.get(), Items.WATER_BUCKET));
	public static final CreateEmiCategory DRAINING = new CreateEmiCategory("draining",
		CreateEmiCategory.doubleItemIcon(AllBlocks.ITEM_DRAIN.get(), Items.WATER_BUCKET));
	public static final CreateEmiCategory AUTOMATIC_SHAPED = new CreateEmiCategory("automatic_shaped",
		CreateEmiCategory.itemIcon(AllBlocks.MECHANICAL_CRAFTER.get()));
	public static final CreateEmiCategory MECHANICAL_CRAFTING = new CreateEmiCategory("mechanical_crafting",
		CreateEmiCategory.itemIcon(AllBlocks.MECHANICAL_CRAFTER.get()));
	public static final CreateEmiCategory SEQUENCED_ASSEMBLY = new CreateEmiCategory("sequenced_assembly",
		CreateEmiCategory.itemIcon(AllItems.PRECISION_MECHANISM.get()));
	public static final CreateEmiCategory MYSTERY_CONVERSION = new CreateEmiCategory("mystery_conversion",
		CreateEmiCategory.itemIcon(AllBlocks.PECULIAR_BELL.get()));

	@Override
	public void register(EmiRegistry registry) {
		AddonCompat.registerSteps();
		registerCategories(registry);

		// If JEI is installed too, EMI imports Create's (and the supported addons') own JEI categories.
		// Ours replace them, so hide the imported copies.
		if (ModList.get().isLoaded("jei")) {
			Set<String> replaced = new HashSet<>(AddonCompat.loadedModIds());
			replaced.add("create");
			registry.removeRecipes(r -> r.getCategory() != null
				&& replaced.contains(r.getCategory().getId().getNamespace()));
		}

		RecipeManager manager = registry.getRecipeManager();

		safely("milling", () -> forType(manager, AllRecipeTypes.MILLING.getType(), AbstractCrushingRecipe.class,
			h -> registry.addRecipe(new MillingEmiRecipe(MILLING, h))));

		safely("crushing", () -> {
			List<RecipeHolder<?>> crushing = all(manager, AllRecipeTypes.CRUSHING.getType());
			forType(manager, AllRecipeTypes.CRUSHING.getType(), AbstractCrushingRecipe.class,
				h -> registry.addRecipe(new CrushingEmiRecipe(CRUSHING, h)));
			// milling recipes whose input has no crushing recipe can also be done by crushing wheels
			forType(manager, AllRecipeTypes.MILLING.getType(), AbstractCrushingRecipe.class, h -> {
				if (crushing.stream().noneMatch(c -> doInputsMatch(h.value(), c.value())))
					registry.addRecipe(new CrushingEmiRecipe(CRUSHING, synthetic("crushing_from_milling", h.id()), h.value()));
			});
		});

		safely("pressing", () -> forType(manager, AllRecipeTypes.PRESSING.getType(), PressingRecipe.class,
			h -> registry.addRecipe(new PressingEmiRecipe(PRESSING, h))));

		safely("fans", () -> registerFans(registry, manager));
		safely("basin", () -> registerBasin(registry, manager));

		safely("sawing", () -> forType(manager, AllRecipeTypes.CUTTING.getType(), CuttingRecipe.class,
			h -> registry.addRecipe(new SawingEmiRecipe(SAWING, h))));

		safely("block_cutting", () -> {
			if (config(() -> AllConfigs.server().recipes.allowStonecuttingOnSaw.get()))
				registerBlockCutting(registry, manager);
		});

		safely("sandpaper_polishing", () -> forType(manager, AllRecipeTypes.SANDPAPER_POLISHING.getType(),
			SandPaperPolishingRecipe.class, h -> registry.addRecipe(new PolishingEmiRecipe(SANDPAPER_POLISHING, h))));

		safely("item_application", () -> {
			forType(manager, AllRecipeTypes.ITEM_APPLICATION.getType(), ItemApplicationRecipe.class,
				h -> registry.addRecipe(new ItemApplicationEmiRecipe(ITEM_APPLICATION, h)));
			for (RecipeHolder<ManualApplicationRecipe> h : LogStrippingFakeRecipes.createRecipes())
				registry.addRecipe(new ItemApplicationEmiRecipe(ITEM_APPLICATION,
					new RecipeHolder<>(synthetic("log_stripping", h.id()), h.value())));
		});

		safely("deploying", () -> registerDeploying(registry, manager));
		safely("spout_filling", () -> forType(manager, AllRecipeTypes.FILLING.getType(), FillingRecipe.class,
			h -> registry.addRecipe(new SpoutFillingEmiRecipe(SPOUT_FILLING, h.id(), h.value()))));
		safely("draining", () -> forType(manager, AllRecipeTypes.EMPTYING.getType(),
			com.simibubi.create.content.fluids.transfer.EmptyingRecipe.class,
			h -> registry.addRecipe(new DrainingEmiRecipe(DRAINING, h.id(), h.value()))));
		// generic container filling / emptying (buckets, bottles, tanks of other mods ...)
		registry.addDeferredRecipes(consumer -> safely("generated fluid recipes",
			() -> FluidContainerRecipes.generate(SPOUT_FILLING, DRAINING, consumer)));

		safely("crafting", () -> registerCrafting(registry, manager));

		safely("sequenced_assembly", () -> forType(manager, AllRecipeTypes.SEQUENCED_ASSEMBLY.getType(),
			SequencedAssemblyRecipe.class, h -> registry.addRecipe(new SequencedAssemblyEmiRecipe(SEQUENCED_ASSEMBLY, h))));

		safely("mystery_conversion", () -> {
			registry.addRecipe(new MysteryConversionEmiRecipe(MYSTERY_CONVERSION, CreateEmi.id("/mystery_conversion/blaze_burner"),
				AllItems.EMPTY_BLAZE_BURNER.asStack(), AllBlocks.BLAZE_BURNER.asStack()));
			registry.addRecipe(new MysteryConversionEmiRecipe(MYSTERY_CONVERSION, CreateEmi.id("/mystery_conversion/haunted_bell"),
				AllBlocks.PECULIAR_BELL.asStack(), AllBlocks.HAUNTED_BELL.asStack()));
		});

		AddonCompat.register(registry);
	}

	private void registerCategories(EmiRegistry registry) {
		for (CreateEmiCategory category : List.of(MILLING, CRUSHING, PRESSING, FAN_WASHING, FAN_SMOKING, FAN_BLASTING,
			FAN_HAUNTING, MIXING, AUTOMATIC_SHAPELESS, AUTOMATIC_BREWING, PACKING, AUTOMATIC_PACKING, SAWING,
			BLOCK_CUTTING, SANDPAPER_POLISHING, ITEM_APPLICATION, DEPLOYING, SPOUT_FILLING, DRAINING, AUTOMATIC_SHAPED,
			MECHANICAL_CRAFTING, SEQUENCED_ASSEMBLY, MYSTERY_CONVERSION))
			registry.addCategory(category);

		workstation(registry, MILLING, AllBlocks.MILLSTONE.asStack());
		workstation(registry, CRUSHING, AllBlocks.CRUSHING_WHEEL.asStack());
		workstation(registry, PRESSING, AllBlocks.MECHANICAL_PRESS.asStack());
		workstation(registry, FAN_WASHING, FanEmiRecipe.Type.WASHING.fanStack());
		workstation(registry, FAN_SMOKING, FanEmiRecipe.Type.SMOKING.fanStack());
		workstation(registry, FAN_BLASTING, FanEmiRecipe.Type.BLASTING.fanStack());
		workstation(registry, FAN_HAUNTING, FanEmiRecipe.Type.HAUNTING.fanStack());
		for (CreateEmiCategory c : List.of(MIXING, AUTOMATIC_SHAPELESS, AUTOMATIC_BREWING)) {
			workstation(registry, c, AllBlocks.MECHANICAL_MIXER.asStack());
			workstation(registry, c, AllBlocks.BASIN.asStack());
		}
		for (CreateEmiCategory c : List.of(PACKING, AUTOMATIC_PACKING)) {
			workstation(registry, c, AllBlocks.MECHANICAL_PRESS.asStack());
			workstation(registry, c, AllBlocks.BASIN.asStack());
		}
		workstation(registry, SAWING, AllBlocks.MECHANICAL_SAW.asStack());
		workstation(registry, BLOCK_CUTTING, AllBlocks.MECHANICAL_SAW.asStack());
		workstation(registry, SANDPAPER_POLISHING, AllItems.SAND_PAPER.asStack());
		workstation(registry, SANDPAPER_POLISHING, AllItems.RED_SAND_PAPER.asStack());
		workstation(registry, DEPLOYING, AllBlocks.DEPLOYER.asStack());
		workstation(registry, DEPLOYING, AllBlocks.DEPOT.asStack());
		workstation(registry, DEPLOYING, AllItems.BELT_CONNECTOR.asStack());
		workstation(registry, SPOUT_FILLING, AllBlocks.SPOUT.asStack());
		workstation(registry, DRAINING, AllBlocks.ITEM_DRAIN.asStack());
		workstation(registry, AUTOMATIC_SHAPED, AllBlocks.MECHANICAL_CRAFTER.asStack());
		workstation(registry, MECHANICAL_CRAFTING, AllBlocks.MECHANICAL_CRAFTER.asStack());
	}

	private static void workstation(EmiRegistry registry, CreateEmiCategory category, net.minecraft.world.item.ItemStack stack) {
		registry.addWorkstation(category, EmiStack.of(stack));
	}

	private void registerFans(EmiRegistry registry, RecipeManager manager) {
		forType(manager, AllRecipeTypes.SPLASHING.getType(), Recipe.class,
			h -> registry.addRecipe(new FanEmiRecipe(FAN_WASHING, FanEmiRecipe.Type.WASHING, h)));
		forType(manager, AllRecipeTypes.HAUNTING.getType(), Recipe.class,
			h -> registry.addRecipe(new FanEmiRecipe(FAN_HAUNTING, FanEmiRecipe.Type.HAUNTING, h)));

		// smoking: all smoker recipes that can be automated
		List<RecipeHolder<?>> smoking = all(manager, RecipeType.SMOKING);
		for (RecipeHolder<?> h : smoking)
			if (AllRecipeTypes.CAN_BE_AUTOMATED.test(h))
				registry.addRecipe(new FanEmiRecipe(FAN_SMOKING, FanEmiRecipe.Type.SMOKING,
					new RecipeHolder<>(synthetic("fan_smoking", h.id()), h.value())));

		// blasting: smelting recipes without a blast furnace variant, plus blast furnace recipes,
		// minus everything a smoker could do (the fan would smoke those instead)
		List<RecipeHolder<?>> blastingRecipes = all(manager, RecipeType.BLASTING);
		List<RecipeHolder<?>> candidates = new ArrayList<>();
		for (RecipeHolder<?> h : all(manager, RecipeType.SMELTING))
			if (h.value() instanceof AbstractCookingRecipe
				&& blastingRecipes.stream().noneMatch(b -> doInputsMatch(h.value(), b.value())))
				candidates.add(h);
		for (RecipeHolder<?> h : blastingRecipes)
			if (h.value() instanceof AbstractCookingRecipe)
				candidates.add(h);
		candidates.removeIf(h -> smoking.stream()
			.anyMatch(s -> doInputsMatch(h.value(), s.value()) && doOutputsMatch(h.value(), s.value())));
		candidates.removeIf(AllRecipeTypes.CAN_BE_AUTOMATED.negate());
		for (RecipeHolder<?> h : candidates)
			registry.addRecipe(new FanEmiRecipe(FAN_BLASTING, FanEmiRecipe.Type.BLASTING,
				new RecipeHolder<>(synthetic("fan_blasting", h.id()), h.value())));
	}

	private void registerBasin(EmiRegistry registry, RecipeManager manager) {
		forType(manager, AllRecipeTypes.MIXING.getType(), BasinRecipe.class,
			h -> registry.addRecipe(new BasinEmiRecipe(MIXING, BasinEmiRecipe.Type.MIXING, h)));
		forType(manager, AllRecipeTypes.COMPACTING.getType(), BasinRecipe.class,
			h -> registry.addRecipe(new BasinEmiRecipe(PACKING, BasinEmiRecipe.Type.COMPACTING, h)));

		if (config(() -> AllConfigs.server().recipes.allowShapelessInMixer.get())) {
			for (RecipeHolder<?> h : manager.getRecipes()) {
				Recipe<?> r = h.value();
				if (r instanceof CraftingRecipe && !(r instanceof ShapedRecipe) && r.getIngredients().size() > 1
					&& !MechanicalPressBlockEntity.canCompress(r) && !AllRecipeTypes.shouldIgnoreInAutomation(h))
					addConverted(registry, AUTOMATIC_SHAPELESS, BasinEmiRecipe.Type.AUTO_SHAPELESS, h, "automatic_shapeless");
			}
		}

		if (config(() -> AllConfigs.server().recipes.allowBrewingInMixer.get()) && Minecraft.getInstance().level != null) {
			for (var h : PotionMixingRecipes.createRecipes(Minecraft.getInstance().level))
				registry.addRecipe(new BasinEmiRecipe(AUTOMATIC_BREWING, BasinEmiRecipe.Type.AUTO_BREWING,
					new RecipeHolder<>(synthetic("automatic_brewing", h.id()), h.value())));
		}

		if (config(() -> AllConfigs.server().recipes.allowShapedSquareInPress.get())) {
			for (RecipeHolder<?> h : manager.getRecipes()) {
				Recipe<?> r = h.value();
				if (r instanceof CraftingRecipe && !(r instanceof MechanicalCraftingRecipe)
					&& MechanicalPressBlockEntity.canCompress(r) && !AllRecipeTypes.shouldIgnoreInAutomation(h))
					addConverted(registry, AUTOMATIC_PACKING, BasinEmiRecipe.Type.AUTO_SQUARE, h, "automatic_packing");
			}
		}
	}

	private void addConverted(EmiRegistry registry, CreateEmiCategory category, BasinEmiRecipe.Type type,
		RecipeHolder<?> original, String prefix) {
		RecipeHolder<BasinRecipe> converted = BasinRecipe.convertShapeless(original);
		registry.addRecipe(new BasinEmiRecipe(category, type,
			new RecipeHolder<>(synthetic(prefix, original.id()), converted.value())));
	}

	private void registerBlockCutting(EmiRegistry registry, RecipeManager manager) {
		List<BlockCuttingEmiRecipe> condensed = new ArrayList<>();
		outer:
		for (RecipeHolder<?> h : all(manager, RecipeType.STONECUTTING)) {
			if (AllRecipeTypes.shouldIgnoreInAutomation(h))
				continue;
			Ingredient input = h.value().getIngredients().get(0);
			for (BlockCuttingEmiRecipe existing : condensed) {
				if (ItemHelper.matchIngredients(input, existing.getInput())) {
					existing.addResult(CreateEmiRecipe.getResultItem(h.value()));
					continue outer;
				}
			}
			BlockCuttingEmiRecipe recipe = new BlockCuttingEmiRecipe(BLOCK_CUTTING, synthetic("block_cutting", h.id()), input);
			recipe.addResult(CreateEmiRecipe.getResultItem(h.value()));
			condensed.add(recipe);
		}
		condensed.forEach(registry::addRecipe);
	}

	private void registerDeploying(EmiRegistry registry, RecipeManager manager) {
		List<RecipeHolder<? extends DeployerApplicationRecipe>> recipes = new ArrayList<>();
		forType(manager, AllRecipeTypes.DEPLOYING.getType(), DeployerApplicationRecipe.class, recipes::add);
		for (RecipeHolder<?> h : all(manager, AllRecipeTypes.SANDPAPER_POLISHING.getType())) {
			RecipeHolder<DeployerApplicationRecipe> converted = DeployerApplicationRecipe.convert(h);
			recipes.add(new RecipeHolder<>(synthetic("deploying", converted.id()), converted.value()));
		}
		for (RecipeHolder<?> h : all(manager, AllRecipeTypes.ITEM_APPLICATION.getType())) {
			RecipeHolder<DeployerApplicationRecipe> converted = ManualApplicationRecipe.asDeploying(h);
			recipes.add(new RecipeHolder<>(synthetic("deploying", converted.id()), converted.value()));
		}
		for (RecipeHolder<? extends DeployerApplicationRecipe> h : recipes)
			if (AllRecipeTypes.CAN_BE_AUTOMATED.test(h))
				registry.addRecipe(new DeployingEmiRecipe(DEPLOYING, h));
	}

	private void registerCrafting(EmiRegistry registry, RecipeManager manager) {
		if (config(() -> AllConfigs.server().recipes.allowRegularCraftingInCrafter.get())) {
			for (RecipeHolder<?> h : manager.getRecipes()) {
				Recipe<?> r = h.value();
				if (AllRecipeTypes.shouldIgnoreInAutomation(h) || !(r instanceof CraftingRecipe))
					continue;
				boolean singleShapeless = !(r instanceof ShapedRecipe) && r.getIngredients().size() == 1;
				boolean shaped = r instanceof ShapedRecipe && r.getType() == RecipeType.CRAFTING;
				if (singleShapeless || shaped)
					registry.addRecipe(new MechanicalCraftingEmiRecipe(AUTOMATIC_SHAPED,
						new RecipeHolder<>(synthetic("automatic_shaped", h.id()), (CraftingRecipe) r)));
			}
		}
		forType(manager, AllRecipeTypes.MECHANICAL_CRAFTING.getType(), CraftingRecipe.class,
			h -> registry.addRecipe(new MechanicalCraftingEmiRecipe(MECHANICAL_CRAFTING, h)));
	}

	// ---- helpers ----

	/**
	 * Id for recipes derived from another recipe. EMI expects ids of generated recipes to start with "/".
	 */
	public static ResourceLocation synthetic(String prefix, ResourceLocation original) {
		return CreateEmi.id("/" + prefix + "/" + original.getNamespace() + "/" + original.getPath());
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static List<RecipeHolder<?>> all(RecipeManager manager, RecipeType<?> type) {
		return new ArrayList<>((List) manager.getAllRecipesFor((RecipeType) type));
	}

	@SuppressWarnings("unchecked")
	public static <T> void forType(RecipeManager manager, RecipeType<?> type, Class<T> recipeClass,
		Consumer<RecipeHolder<? extends T>> consumer) {
		for (RecipeHolder<?> h : all(manager, type)) {
			if (!recipeClass.isInstance(h.value()))
				continue;
			try {
				consumer.accept((RecipeHolder<? extends T>) h);
			} catch (RuntimeException e) {
				LOGGER.warn("[Create EMI] Skipping recipe {}: {}", h.id(), e.toString());
			}
		}
	}

	static boolean doInputsMatch(Recipe<?> recipe1, Recipe<?> recipe2) {
		if (recipe1.getIngredients().isEmpty() || recipe2.getIngredients().isEmpty())
			return false;
		var matchingStacks = recipe1.getIngredients().getFirst().getItems();
		if (matchingStacks.length == 0)
			return false;
		return recipe2.getIngredients().getFirst().test(matchingStacks[0]);
	}

	static boolean doOutputsMatch(Recipe<?> recipe1, Recipe<?> recipe2) {
		return ItemHelper.sameItem(CreateEmiRecipe.getResultItem(recipe1), CreateEmiRecipe.getResultItem(recipe2));
	}

	/** Reads one of Create's server config toggles; defaults to enabled if the config is not available. */
	public static boolean config(BooleanSupplier value) {
		try {
			return value.getAsBoolean();
		} catch (RuntimeException e) {
			return true;
		}
	}

	public static void safely(String what, Runnable action) {
		try {
			action.run();
		} catch (RuntimeException | LinkageError e) {
			LOGGER.error("[Create EMI] Failed to register {} recipes", what, e);
		}
	}
}
