package dev.createemi.compat.createbigcannons;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedKinetics;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import rbasamoyai.createbigcannons.crafting.boring.CannonDrillBlock;
import rbasamoyai.createbigcannons.crafting.boring.DrillBoringBlockRecipe;
import rbasamoyai.createbigcannons.index.CBCBlocks;

/** Boring out cannon blocks with the cannon drill. Port of Create Big Cannons' DrillBoringCategory (MIT, Cannoneers of Create). */
public class DrillBoringEmiRecipe extends CbcBlockEmiRecipe {

	private final BlockState bored;

	public DrillBoringEmiRecipe(EmiRecipeCategory category, ResourceLocation id, DrillBoringBlockRecipe recipe) {
		super(category, id, 177, 77);
		List<ItemStack> ingredients = recipe.ingredients();
		inputs.add(items(ingredients));
		outputs.add(EmiStack.of(recipe.getResultBlock()));

		Direction.Axis axis = AllBlocks.SHAFT.getDefaultState().getValue(BlockStateProperties.AXIS);
		Block block = !ingredients.isEmpty() && ingredients.get(0).getItem() instanceof BlockItem item ? item.getBlock() : Blocks.BARRIER;
		BlockState state = block.defaultBlockState();
		if (state.hasProperty(BlockStateProperties.FACING))
			state = state.setValue(BlockStateProperties.FACING, Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE));
		if (state.hasProperty(BlockStateProperties.AXIS))
			state = state.setValue(BlockStateProperties.AXIS, axis);
		this.bored = state;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		texture(widgets, AllGuiTextures.JEI_SHADOW, 35, 28);
		texture(widgets, AllGuiTextures.JEI_SHADOW, 97, 36);
		texture(widgets, AllGuiTextures.JEI_LONG_ARROW, 54, 54);
		scene(widgets, g -> {
			int scale = 23;
			PoseStack ms = g.pose();
			ms.pushPose();
			ms.translate(45, 35, 10);
			ms.mulPose(Axis.XP.rotationDegrees(-12.5f));
			ms.mulPose(Axis.YP.rotationDegrees(60.0f));
			float angle = AnimatedKinetics.getCurrentAngle();
			AnimatedKinetics.defaultBlockElement(CBCBlocks.CANNON_DRILL.getDefaultState()
					.setValue(CannonDrillBlock.STATE, MechanicalPistonBlock.PistonState.RETRACTED))
				.rotateBlock(0, 180, 0)
				.scale(scale)
				.render(g);
			AnimatedKinetics.defaultBlockElement(AllBlocks.SHAFT.getDefaultState())
				.rotateBlock(0, angle, -90)
				.scale(scale)
				.render(g);
			AnimatedKinetics.defaultBlockElement(bored)
				.rotateBlock(90, 0, angle)
				.atLocal(0, 0, 2)
				.scale(scale)
				.render(g);
			AnimatedKinetics.defaultBlockElement(AllBlocks.MECHANICAL_BEARING.getDefaultState())
				.atLocal(0, 0, 3)
				.scale(scale)
				.render(g);
			AnimatedKinetics.defaultBlockElement(AllPartialModels.BEARING_TOP)
				.rotateBlock(-90, 0, angle)
				.atLocal(0, 0, 3)
				.scale(scale)
				.render(g);
			AnimatedKinetics.defaultBlockElement(AllPartialModels.SHAFT_HALF)
				.rotateBlock(0, 0, angle)
				.atLocal(0, 0, 3)
				.scale(scale)
				.render(g);
			ms.popPose();
		});
		slot(widgets, inputs.get(0), 21, 51);
		outputSlot(widgets, outputs.get(0), 141, 51);
	}
}
