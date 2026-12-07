package dev.createemi.compat.createbigcannons;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedKinetics;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluids;
import rbasamoyai.createbigcannons.crafting.BlockRecipeIngredient;
import rbasamoyai.createbigcannons.crafting.builtup.BuiltUpHeatingRecipe;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuilderBlock;
import rbasamoyai.createbigcannons.crafting.builtup.CannonBuilderBlock.BuilderState;
import rbasamoyai.createbigcannons.index.CBCBlocks;
import rbasamoyai.createbigcannons.index.CBCGuiTextures;

/** Built-up cannon heating. Port of Create Big Cannons' BuiltUpHeatingCategory (MIT, Cannoneers of Create). */
public class BuiltUpHeatingEmiRecipe extends CbcBlockEmiRecipe {

	public BuiltUpHeatingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, BuiltUpHeatingRecipe recipe) {
		super(category, id, 177, 103);
		for (BlockRecipeIngredient layer : recipe.layers())
			inputs.add(items(layer.getBlockItems()));
		outputs.add(EmiStack.of(recipe.getResultBlock()));
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 23, 55);
		texture(widgets, AllGuiTextures.JEI_SHADOW, 99, 55);
		texture(widgets, AllGuiTextures.JEI_LIGHT, 118, 65);
		scene(widgets, g -> {
			CBCGuiTextures.CANNON_BUILDING_ARROW.render(g, 83, 34);
			int scale = 24;
			PoseStack ms = g.pose();

			ms.pushPose();
			ms.translate(33, 59, 0);
			ms.mulPose(Axis.XP.rotationDegrees(-12.5f));
			ms.mulPose(Axis.YP.rotationDegrees(22.5f));
			AnimatedKinetics.defaultBlockElement(CBCBlocks.CANNON_BUILDER.getDefaultState()
					.setValue(CannonBuilderBlock.STATE, BuilderState.ACTIVATED))
				.rotateBlock(0, 180, 0)
				.scale(scale)
				.render(g);
			AnimatedKinetics.defaultBlockElement(AllBlocks.SHAFT.getDefaultState())
				.rotateBlock(0, AnimatedKinetics.getCurrentAngle(), -90)
				.scale(scale)
				.render(g);
			ms.popPose();

			ms.pushPose();
			ms.translate(109, 59, 0);
			ms.mulPose(Axis.XP.rotationDegrees(-12.5f));
			ms.mulPose(Axis.YP.rotationDegrees(22.5f));
			AnimatedKinetics.defaultBlockElement(AllPartialModels.ENCASED_FAN_INNER)
				.rotateBlock(180, 0, AnimatedKinetics.getCurrentAngle() * 16)
				.scale(scale)
				.render(g);
			AnimatedKinetics.defaultBlockElement(AllBlocks.ENCASED_FAN.getDefaultState())
				.rotateBlock(0, 180, 0)
				.scale(scale)
				.render(g);
			GuiGameElement.of(Fluids.LAVA)
				.rotateBlock(0, 180, 0)
				.atLocal(0, 0, 2)
				.scale(scale)
				.render(g);
			ms.popPose();
		});

		int base = width / 2 - 11 * inputs.size() + 1;
		for (int i = 0; i < inputs.size(); i++)
			slot(widgets, inputs.get(i), base + i * 22, 5);
		outputSlot(widgets, outputs.get(0), width / 2 - 9, 80);
	}
}
