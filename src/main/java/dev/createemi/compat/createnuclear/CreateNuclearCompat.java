package dev.createemi.compat.createnuclear;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;

import dev.createemi.CreateEmi;
import dev.createemi.emi.CreateEmiCategory;
import dev.createemi.emi.recipe.FanEmiRecipe;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.nuclearteam.createnuclear.CNBlocks;
import net.nuclearteam.createnuclear.CNRecipeTypes;
import net.nuclearteam.createnuclear.content.kinetics.fan.processing.EnrichedRecipe;
import net.nuclearteam.createnuclear.content.kinetics.fan.processing.SnowPowderRecipe;

/**
 * Create: Nuclear (modid {@code createnuclear}). Only loaded when that mod is installed.
 * <p>
 * Create Nuclear only ships a JEI plugin. Its own recipe types are two fan processing types:
 * bulk enriching (fan behind enriching fire) and snow powder (fan behind powder snow).
 * When Create: Dragons Plus is installed, Nuclear hands its snow powder recipes to CDP's bulk
 * freezing, which {@link dev.createemi.compat.cdp.CdpCompat} already shows, so the separate
 * category is skipped then (same as Nuclear's JEI plugin does).
 */
public final class CreateNuclearCompat {

	public static final String MOD_ID = "createnuclear";

	private CreateNuclearCompat() {}

	/** Encased fan renamed like Nuclear's JEI catalyst ("Fan behind Enriched Fire" ...). */
	private static ItemStack fan(String name) {
		ItemStack fan = AllBlocks.ENCASED_FAN.asStack();
		fan.set(DataComponents.CUSTOM_NAME,
			Component.translatable("create.recipe." + name + ".fan").withStyle(s -> s.withItalic(false)));
		return fan;
	}

	public static void register(EmiRegistry registry) {
		var manager = registry.getRecipeManager();

		CreateEmiCategory enriched = new CreateEmiCategory(CreateEmi.id(MOD_ID + "/fan_enriched"),
			Component.translatable("createnuclear.enriched.fan.recipe"),
			CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), CNBlocks.ENRICHING_CAMPFIRE.get()));
		registry.addCategory(enriched);
		registry.addWorkstation(enriched, EmiStack.of(fan("fan_enriched")));
		registry.addWorkstation(enriched, EmiStack.of(CNBlocks.ENRICHING_CAMPFIRE.get()));
		for (var h : manager.getAllRecipesFor(CNRecipeTypes.ENRICHED.<SingleRecipeInput, EnrichedRecipe>getType()))
			registry.addRecipe(new FanEmiRecipe(enriched, true,
				g -> FanEmiRecipe.renderAttached(g, GuiGameElement.of(CNBlocks.ENRICHING_FIRE.getDefaultState())), h));

		if (!ModList.get().isLoaded("create_dragons_plus")) {
			CreateEmiCategory snowPowder = new CreateEmiCategory(CreateEmi.id(MOD_ID + "/fan_snow_powder"),
				Component.translatable("createnuclear.snow_powder.fan.recipe"),
				CreateEmiCategory.doubleItemIcon(AllItems.PROPELLER.get(), Items.POWDER_SNOW_BUCKET));
			registry.addCategory(snowPowder);
			registry.addWorkstation(snowPowder, EmiStack.of(fan("fan_snow_powder")));
			for (var h : manager.getAllRecipesFor(CNRecipeTypes.SNOW_POWDER.<SingleRecipeInput, SnowPowderRecipe>getType()))
				registry.addRecipe(new FanEmiRecipe(snowPowder, false,
					g -> FanEmiRecipe.renderAttached(g, GuiGameElement.of(Blocks.POWDER_SNOW.defaultBlockState())), h));
		}
	}
}
