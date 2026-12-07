package dev.createemi.compat.createbigcannons;

import java.util.Arrays;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.createemi.emi.CreateEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastingRecipe;
import rbasamoyai.createbigcannons.crafting.casting.FluidCastingTimeHandler;
import rbasamoyai.createbigcannons.index.CBCBlockPartials;
import rbasamoyai.createbigcannons.index.CBCGuiTextures;

/**
 * Pouring molten metal into a cannon cast. Port of Create Big Cannons' CannonCastingCategory and
 * CannonCastGuiElement (MIT, Cannoneers of Create).
 */
public class CannonCastingEmiRecipe extends CbcBlockEmiRecipe {

	private final CannonCastShape shape;
	private final EmiStack mould;
	private final float castingSeconds;

	public CannonCastingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, CannonCastingRecipe recipe) {
		super(category, id, 177, 103);
		this.shape = recipe.shape();
		int amount = shape.fluidSize();
		List<FluidStack> fluids = Arrays.stream(recipe.ingredient().getStacks()).map(fs -> fs.copyWithAmount(amount)).toList();
		inputs.add(EmiIngredient.of(fluids.stream().map(CreateEmiRecipe::fluid).toList()));
		outputs.add(EmiStack.of(recipe.getResultBlock()));
		this.mould = EmiStack.of(shape.castMould());
		catalysts.add(mould);
		Fluid first = fluids.isEmpty() ? null : fluids.get(0).getFluid();
		this.castingSeconds = first == null ? 0 : FluidCastingTimeHandler.getCastingTime(first) / 20f;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		scene(widgets, g -> {
			CBCGuiTextures.CANNON_CAST_SHADOW.render(g, 40, 45);

			PoseStack ms = g.pose();
			ms.pushPose();
			ms.translate(width / 2 - 15, 55, 200);
			ms.mulPose(Axis.XP.rotationDegrees(-22.5f));
			ms.mulPose(Axis.YP.rotationDegrees(22.5f));
			GuiGameElement.of(CBCBlockPartials.cannonCastFor(shape))
				.atLocal(0, 0.25, 0)
				.scale(23)
				.render(g);
			ms.popPose();

			CBCGuiTextures.CASTING_ARROW.render(g, 21, 47);
			CBCGuiTextures.CASTING_ARROW_1.render(g, 124, 27);

			var font = Minecraft.getInstance().font;
			Component text = Component.translatable("recipe.createbigcannons.casting_time",
				String.format("%.2f", castingSeconds));
			g.drawString(font, text, (177 - font.width(text)) / 2, 90, 0x404040, false);
		});
		slot(widgets, inputs.get(0), 16, 27);
		outputSlot(widgets, outputs.get(0), 142, 62);
		slot(widgets, mould, 80, 5).catalyst(true);
	}
}
