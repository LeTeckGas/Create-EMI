package dev.createemi.emi;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.emi.emi.api.neoforge.NeoForgeEmiIngredient;
import dev.emi.emi.api.neoforge.NeoForgeEmiStack;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Base class for all Create recipes shown in EMI.
 * <p>
 * Layout coordinates used by subclasses are the same as in Create's JEI categories
 * (the top-left corner of the 16x16 item inside a slot), so layouts could be ported 1:1.
 */
public abstract class CreateEmiRecipe implements EmiRecipe {

	protected final EmiRecipeCategory category;
	@Nullable
	protected final ResourceLocation id;
	protected final int width;
	protected final int height;

	protected final List<EmiIngredient> inputs = new ArrayList<>();
	protected final List<EmiStack> outputs = new ArrayList<>();
	protected final List<EmiIngredient> catalysts = new ArrayList<>();

	protected CreateEmiRecipe(EmiRecipeCategory category, @Nullable ResourceLocation id, int width, int height) {
		this.category = category;
		this.id = id;
		this.width = width;
		this.height = height;
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return category;
	}

	@Override
	public @Nullable ResourceLocation getId() {
		return id;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return inputs;
	}

	@Override
	public List<EmiStack> getOutputs() {
		return outputs;
	}

	@Override
	public List<EmiIngredient> getCatalysts() {
		return catalysts;
	}

	@Override
	public int getDisplayWidth() {
		return width;
	}

	@Override
	public int getDisplayHeight() {
		return height;
	}

	// ---- conversion helpers ----

	public static EmiIngredient ing(Ingredient ingredient) {
		return EmiIngredient.of(ingredient);
	}

	public static EmiIngredient ing(Ingredient ingredient, int count) {
		return EmiIngredient.of(ingredient, count);
	}

	public static EmiIngredient fluid(SizedFluidIngredient ingredient) {
		return NeoForgeEmiIngredient.of(ingredient);
	}

	public static EmiStack fluid(FluidStack stack) {
		return NeoForgeEmiStack.of(stack);
	}

	public static EmiStack stack(ItemStack stack) {
		return EmiStack.of(stack);
	}

	public static EmiStack output(ProcessingOutput output) {
		EmiStack stack = EmiStack.of(output.getStack());
		if (output.getChance() != 1)
			stack.setChance(output.getChance());
		return stack;
	}

	public static ItemStack getResultItem(Recipe<?> recipe) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null)
			return ItemStack.EMPTY;
		return recipe.getResultItem(level.registryAccess());
	}

	public static Component notConsumedTooltip() {
		return CreateLang.translateDirect("recipe.deploying.not_consumed").withStyle(ChatFormatting.GOLD);
	}

	// ---- widget helpers ----

	/** Adds a slot with Create's slot texture. x/y are JEI coordinates (item position). */
	protected SlotWidget slot(WidgetHolder widgets, EmiIngredient ingredient, int x, int y) {
		return slot(widgets, ingredient, x, y, AllGuiTextures.JEI_SLOT);
	}

	/** Adds an output slot (recipe context, Create chance texture when needed). */
	protected SlotWidget outputSlot(WidgetHolder widgets, EmiStack stack, int x, int y) {
		AllGuiTextures bg = stack.getChance() != 1 ? AllGuiTextures.JEI_CHANCE_SLOT : AllGuiTextures.JEI_SLOT;
		return slot(widgets, stack, x, y, bg).recipeContext(this);
	}

	protected SlotWidget slot(WidgetHolder widgets, EmiIngredient ingredient, int x, int y, @Nullable AllGuiTextures background) {
		if (background != null)
			widgets.addDrawable(x - 1, y - 1, background.getWidth(), background.getHeight(),
				(graphics, mx, my, delta) -> background.render(graphics, 0, 0));
		return widgets.addSlot(ingredient, x - 1, y - 1)
			.drawBack(false);
	}

	/**
	 * Adds a free-form drawing (3D scene, text, ...) covering the whole recipe area.
	 * Add these before slots so slot items are drawn on top, as in JEI.
	 */
	protected void scene(WidgetHolder widgets, java.util.function.Consumer<net.minecraft.client.gui.GuiGraphics> renderer) {
		widgets.addDrawable(0, 0, 0, 0, (graphics, mx, my, delta) -> renderer.accept(graphics));
	}

	/** Adds a texture from Create's JEI widget sheet. */
	protected static void texture(WidgetHolder widgets, AllGuiTextures texture, int x, int y) {
		widgets.addDrawable(x, y, texture.getWidth(), texture.getHeight(),
			(graphics, mx, my, delta) -> texture.render(graphics, 0, 0));
	}
}
