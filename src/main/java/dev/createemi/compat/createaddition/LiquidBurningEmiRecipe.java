package dev.createemi.compat.createaddition;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipe;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.createemi.animation.AnimatedBlazeBurner;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * Liquid fuel for the blaze burner, fed through a straw.
 * Port of Create Crafts &amp; Additions' LiquidBurningCategory (MIT, mrh0).
 */
public class LiquidBurningEmiRecipe extends CreateEmiRecipe {

	private static final AnimatedBlazeBurner HEATER = new AnimatedBlazeBurner();

	private final HeatCondition heat;
	private final int burnTime;
	private final EmiStack straw = EmiStack.of(CAItems.STRAW.get());
	private final EmiIngredient buckets;

	public LiquidBurningEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends LiquidBurningRecipe> holder) {
		super(category, holder.id(), 177, 53);
		LiquidBurningRecipe recipe = holder.value();
		this.heat = recipe.isSuperheated() ? HeatCondition.SUPERHEATED : HeatCondition.HEATED;
		this.burnTime = recipe.getBurnTime();
		inputs.add(fluid(recipe.getFluidInput()));
		catalysts.add(straw);
		List<EmiStack> bucketStacks = Arrays.stream(recipe.getFluidInput().getFluids())
			.filter(Objects::nonNull)
			.map(f -> new ItemStack(f.getFluid().getBucket()))
			.filter(s -> !s.isEmpty() && !s.is(Items.BUCKET))
			.map(EmiStack::of)
			.toList();
		this.buckets = EmiIngredient.of(bucketStacks);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		int center = width / 2;
		texture(widgets, AllGuiTextures.JEI_LIGHT, 81, 38);
		texture(widgets, AllGuiTextures.JEI_HEAT_BAR, 4, 30);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, center + 3, 8);
		scene(widgets, g -> {
			var font = Minecraft.getInstance().font;
			g.drawString(font, Util.formatTime(burnTime), center + 48, 36, 0xFFFFFF);
			g.drawString(font, CreateLang.translateDirect(heat.getTranslationKey()), 9, 36, heat.getColor());
			HEATER.withHeat(heat.visualizeAsBlazeBurner()).draw(g, center + 3, 5);
		});
		slot(widgets, straw, center - 56, 3).catalyst(true);
		if (!buckets.isEmpty())
			slot(widgets, buckets, center - 36, 3);
		slot(widgets, inputs.get(0), center - 16, 3);
	}
}
