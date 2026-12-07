package dev.createemi.emi.recipe;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.createemi.animation.AnimatedKinetics;
import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.widget.WidgetHolder;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

/** Bulk washing / smoking / blasting / haunting via encased fan. Port of Create's ProcessingViaFanCategory. */
public class FanEmiRecipe extends CreateEmiRecipe {

	private static final int SCALE = 24;

	public enum Type {
		WASHING("fan_washing", false, g -> GuiGameElement.of(Fluids.WATER)
			.scale(SCALE).atLocal(0, 0, 2).lighting(AnimatedKinetics.DEFAULT_LIGHTING).render(g)),
		SMOKING("fan_smoking", true, g -> GuiGameElement.of(Blocks.FIRE.defaultBlockState())
			.scale(SCALE).atLocal(0, 0, 2).lighting(AnimatedKinetics.DEFAULT_LIGHTING).render(g)),
		BLASTING("fan_blasting", true, g -> GuiGameElement.of(Fluids.LAVA)
			.scale(SCALE).atLocal(0, 0, 2).lighting(AnimatedKinetics.DEFAULT_LIGHTING).render(g)),
		HAUNTING("fan_haunting", true, g -> GuiGameElement.of(Blocks.SOUL_FIRE.defaultBlockState())
			.scale(SCALE).atLocal(0, 0, 2).lighting(AnimatedKinetics.DEFAULT_LIGHTING).render(g));

		public final String name;
		final boolean lightShadow;
		final Consumer<GuiGraphics> attachedBlock;

		Type(String name, boolean lightShadow, Consumer<GuiGraphics> attachedBlock) {
			this.name = name;
			this.lightShadow = lightShadow;
			this.attachedBlock = attachedBlock;
		}

		/** An encased fan renamed like in Create's JEI integration ("Bulk Washing" fan etc.). */
		public ItemStack fanStack() {
			ItemStack stack = AllBlocks.ENCASED_FAN.asStack();
			stack.set(DataComponents.CUSTOM_NAME, CreateLang.translateDirect("recipe." + name + ".fan")
				.withStyle(style -> style.withItalic(false)));
			return stack;
		}
	}

	private final Type type;
	private final boolean multiOutput;

	public FanEmiRecipe(EmiRecipeCategory category, Type type, RecipeHolder<? extends Recipe<?>> holder) {
		super(category, holder.id(), 178, 72);
		this.type = type;
		Recipe<?> recipe = holder.value();
		inputs.add(ing(recipe.getIngredients().get(0)));
		if (recipe instanceof StandardProcessingRecipe<?> processing) {
			multiOutput = true;
			for (ProcessingOutput output : processing.getRollableResults())
				outputs.add(output(output));
		} else {
			multiOutput = false;
			outputs.add(stack(getResultItem(recipe)));
		}
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		int xOffsetAmount = multiOutput ? 1 - Math.min(3, outputs.size()) : 0;

		texture(widgets, AllGuiTextures.JEI_SHADOW, 46, 29);
		texture(widgets, type.lightShadow ? AllGuiTextures.JEI_LIGHT : AllGuiTextures.JEI_SHADOW, 65, 39);
		texture(widgets, AllGuiTextures.JEI_LONG_ARROW, 7 * xOffsetAmount + 54, 51);

		scene(widgets, g -> {
			PoseStack ms = g.pose();
			ms.pushPose();
			ms.translate(56, 33, 0);
			ms.mulPose(Axis.XP.rotationDegrees(-12.5f));
			ms.mulPose(Axis.YP.rotationDegrees(22.5f));

			AnimatedKinetics.defaultBlockElement(AllPartialModels.ENCASED_FAN_INNER)
				.rotateBlock(180, 0, AnimatedKinetics.getCurrentAngle() * 16)
				.scale(SCALE)
				.render(g);

			AnimatedKinetics.defaultBlockElement(AllBlocks.ENCASED_FAN.getDefaultState())
				.rotateBlock(0, 180, 0)
				.atLocal(0, 0, 0)
				.scale(SCALE)
				.render(g);

			type.attachedBlock.accept(g);
			ms.popPose();
		});

		if (!multiOutput) {
			slot(widgets, inputs.get(0), 21, 48);
			outputSlot(widgets, outputs.get(0), 141, 48);
			return;
		}

		slot(widgets, inputs.get(0), 5 * xOffsetAmount + 21, 48);
		boolean excessive = outputs.size() > 9;
		for (int i = 0; i < outputs.size(); i++) {
			int xOffset = (i % 3) * 19 + 9 * xOffsetAmount;
			int yOffset = (i / 3) * -19 + (excessive ? 8 : 0);
			outputSlot(widgets, outputs.get(i), 141 + xOffset, 48 + yOffset);
		}
	}
}
