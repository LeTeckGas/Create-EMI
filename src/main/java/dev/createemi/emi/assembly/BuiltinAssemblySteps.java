package dev.createemi.emi.assembly;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedDeployer;
import dev.createemi.animation.AnimatedPress;
import dev.createemi.animation.AnimatedSaw;
import dev.createemi.animation.AnimatedSpout;
import dev.createemi.api.AssemblyStep;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** Port of Create's JEI SequencedAssemblySubCategory implementations, plus a generic fallback. */
public final class BuiltinAssemblySteps {

	private BuiltinAssemblySteps() {}

	/** Adds a slot with Create's slot texture; x/y are item coordinates like in JEI. */
	static SlotWidget slot(WidgetHolder widgets, dev.emi.emi.api.stack.EmiIngredient ingredient, int x, int y) {
		widgets.addDrawable(x - 1, y - 1, 18, 18, (g, mx, my, d) -> AllGuiTextures.JEI_SLOT.render(g, 0, 0));
		return widgets.addSlot(ingredient, x - 1, y - 1).drawBack(false);
	}

	public static class Pressing implements AssemblyStep {
		private final AnimatedPress press = new AnimatedPress(false);

		@Override
		public int getWidth() {
			return 25;
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			PoseStack ms = graphics.pose();
			press.offset = index;
			ms.pushPose();
			ms.translate(-5, 50, 0);
			ms.scale(.6f, .6f, .6f);
			press.draw(graphics, getWidth() / 2, 0);
			ms.popPose();
		}
	}

	public static class Spouting implements AssemblyStep {
		private final AnimatedSpout spout = new AnimatedSpout();

		@Override
		public int getWidth() {
			return 25;
		}

		@Override
		public void addWidgets(WidgetHolder widgets, SequencedRecipe<?> step, int x) {
			List<SizedFluidIngredient> fluids = step.getRecipe().getFluidIngredients();
			if (!fluids.isEmpty())
				slot(widgets, CreateEmiRecipe.fluid(fluids.get(0)), x + 4, 15);
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			List<SizedFluidIngredient> fluids = step.getRecipe().getFluidIngredients();
			if (fluids.isEmpty() || fluids.get(0).getFluids().length == 0)
				return;
			PoseStack ms = graphics.pose();
			spout.offset = index;
			ms.pushPose();
			ms.translate(-7, 50, 0);
			ms.scale(.75f, .75f, .75f);
			spout.withFluids(Arrays.asList(fluids.get(0).getFluids()))
				.draw(graphics, getWidth() / 2, 0);
			ms.popPose();
		}
	}

	public static class Deploying implements AssemblyStep {
		private final AnimatedDeployer deployer = new AnimatedDeployer();

		@Override
		public int getWidth() {
			return 25;
		}

		@Override
		public void addWidgets(WidgetHolder widgets, SequencedRecipe<?> step, int x) {
			List<Ingredient> ingredients = step.getRecipe().getIngredients();
			if (ingredients.size() < 2)
				return;
			SlotWidget slot = slot(widgets, CreateEmiRecipe.ing(ingredients.get(1)), x + 4, 15);
			if (step.getAsAssemblyRecipe() instanceof DeployerApplicationRecipe deployerRecipe
				&& deployerRecipe.shouldKeepHeldItem())
				slot.appendTooltip(CreateEmiRecipe.notConsumedTooltip());
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			PoseStack ms = graphics.pose();
			deployer.offset = index;
			ms.pushPose();
			ms.translate(-7, 50, 0);
			ms.scale(.75f, .75f, .75f);
			deployer.draw(graphics, getWidth() / 2, 0);
			ms.popPose();
		}
	}

	public static class Cutting implements AssemblyStep {
		private final AnimatedSaw saw = new AnimatedSaw();

		@Override
		public int getWidth() {
			return 25;
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			PoseStack ms = graphics.pose();
			ms.pushPose();
			ms.translate(0, 51.5f, 0);
			ms.scale(.6f, .6f, .6f);
			saw.draw(graphics, getWidth() / 2, 30);
			ms.popPose();
		}
	}

	/**
	 * Fallback for step types from addons without a dedicated renderer: shows the machine
	 * the step needs as a large item and slots for its extra ingredients.
	 */
	public static class Generic implements AssemblyStep {

		@Override
		public int getWidth() {
			return 25;
		}

		@Override
		public void addWidgets(WidgetHolder widgets, SequencedRecipe<?> step, int x) {
			List<Ingredient> items = new ArrayList<>();
			List<SizedFluidIngredient> fluids = new ArrayList<>();
			try {
				step.getAsAssemblyRecipe().addAssemblyIngredients(items);
				step.getAsAssemblyRecipe().addAssemblyFluidIngredients(fluids);
			} catch (RuntimeException ignored) {
			}
			int y = 15;
			for (Ingredient ingredient : items) {
				if (ingredient.isEmpty())
					continue;
				slot(widgets, CreateEmiRecipe.ing(ingredient), x + 4, y);
				y += 19;
			}
			for (SizedFluidIngredient fluid : fluids) {
				slot(widgets, CreateEmiRecipe.fluid(fluid), x + 4, y);
				y += 19;
			}
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			ItemStack machine = machineOf(step);
			if (machine.isEmpty())
				return;
			PoseStack ms = graphics.pose();
			ms.pushPose();
			ms.translate(getWidth() / 2f - 12, 52, 100);
			GuiGameElement.of(machine).scale(1.5).render(graphics);
			ms.popPose();
		}

		private static ItemStack machineOf(SequencedRecipe<?> step) {
			Set<ItemLike> machines = new LinkedHashSet<>();
			try {
				step.getAsAssemblyRecipe().addRequiredMachines(machines);
			} catch (RuntimeException ignored) {
			}
			for (ItemLike machine : machines)
				return new ItemStack(machine);
			return ItemStack.EMPTY;
		}
	}
}
