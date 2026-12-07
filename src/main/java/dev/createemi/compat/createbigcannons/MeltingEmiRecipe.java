package dev.createemi.compat.createbigcannons;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.basin.BasinRecipe;

import dev.createemi.emi.recipe.BasinEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.crafting.RecipeHolder;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/**
 * Basin melting under a foundry lid. Port of Create Big Cannons' MeltingCategory and
 * BasinFoundryLidElement (MIT, Cannoneers of Create).
 */
public class MeltingEmiRecipe extends BasinEmiRecipe {

	public MeltingEmiRecipe(EmiRecipeCategory category, RecipeHolder<? extends BasinRecipe> holder) {
		super(category, Type.MIXING, holder);
	}

	@Override
	protected void drawMachine(GuiGraphics g) {
		PoseStack ms = g.pose();
		ms.pushPose();
		ms.translate(width / 2 + 3, 34, 200);
		ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
		ms.mulPose(Axis.YP.rotationDegrees(22.5f));
		int scale = 23;
		GuiGameElement.of(CBCBlocks.BASIN_FOUNDRY_LID.getDefaultState())
			.atLocal(0, 0.65, 0)
			.scale(scale)
			.render(g);
		GuiGameElement.of(AllBlocks.BASIN.getDefaultState())
			.atLocal(0, 1.65, 0)
			.scale(scale)
			.render(g);
		ms.popPose();
	}
}
