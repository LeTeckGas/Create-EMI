package dev.createemi.emi.recipe;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedKinetics;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;

/** Manual item application (e.g. andesite alloy on logs). Port of Create's ItemApplicationCategory. */
public class ItemApplicationEmiRecipe extends CreateEmiRecipe {

	private final boolean keepHeldItem;

	public ItemApplicationEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends ItemApplicationRecipe> holder) {
		super(category, holder.id(), 177, 60);
		ItemApplicationRecipe recipe = holder.value();
		inputs.add(ing(recipe.getProcessedItem()));
		keepHeldItem = recipe.shouldKeepHeldItem();
		if (keepHeldItem)
			catalysts.add(ing(recipe.getRequiredHeldItem()));
		else
			inputs.add(ing(recipe.getRequiredHeldItem()));
		for (ProcessingOutput output : recipe.getRollableResults())
			outputs.add(output(output));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 62, 47);
		texture(widgets, AllGuiTextures.JEI_DOWN_ARROW, 74, 10);

		// render the block that is currently cycled in the input slot (EMI cycles once per second)
		List<EmiStack> processed = inputs.get(0).getEmiStacks();
		scene(widgets, g -> {
			if (processed.isEmpty())
				return;
			EmiStack shown = processed.get((int) (System.currentTimeMillis() / 1000 % processed.size()));
			if (!(shown.getItemStack().getItem() instanceof BlockItem blockItem))
				return;
			BlockState state = blockItem.getBlock().defaultBlockState();
			PoseStack ms = g.pose();
			ms.pushPose();
			ms.translate(74, 51, 100);
			ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
			ms.mulPose(Axis.YP.rotationDegrees(22.5f));
			GuiGameElement.of(state)
				.lighting(AnimatedKinetics.DEFAULT_LIGHTING)
				.scale(20)
				.render(g);
			ms.popPose();
		});

		slot(widgets, inputs.get(0), 27, 38);
		SlotWidget hand = slot(widgets, keepHeldItem ? catalysts.get(0) : inputs.get(1), 51, 5);
		if (keepHeldItem)
			hand.appendTooltip(notConsumedTooltip());

		boolean single = outputs.size() == 1;
		for (int i = 0; i < outputs.size(); i++) {
			int xOffset = i % 2 == 0 ? 0 : 19;
			int yOffset = (i / 2) * -19;
			outputSlot(widgets, outputs.get(i), single ? 132 : 132 + xOffset, 38 + yOffset);
		}
	}
}
