package dev.createemi.compat.createaddition;

import com.mojang.math.Axis;
import com.mrh0.createaddition.blocks.tesla_coil.TeslaCoilBlock;
import com.mrh0.createaddition.index.CABlocks;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;

import dev.createemi.animation.AnimatedKinetics;
import dev.createemi.api.AssemblyStep;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/**
 * Sequenced assembly steps of Create Crafts &amp; Additions. Port of its ChargingAssemblySubCategory
 * and RollingMillAssemblySubCategory (MIT, mrh0).
 */
public final class CreateAdditionSteps {

	private CreateAdditionSteps() {}

	public static class Charging implements AssemblyStep {
		@Override
		public int getWidth() {
			return 25;
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			var ms = graphics.pose();
			ms.pushPose();
			ms.translate(-5, 50, 0);
			ms.scale(.6f, .6f, .6f);
			ms.translate(getWidth() / 2, 0, 200);
			ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
			ms.mulPose(Axis.YP.rotationDegrees(22.5f));
			AnimatedKinetics.defaultBlockElement(CABlocks.TESLA_COIL.getDefaultState()
					.setValue(TeslaCoilBlock.FACING, Direction.UP)
					.setValue(TeslaCoilBlock.POWERED, true))
				.scale(24)
				.render(graphics);
			ms.popPose();
		}
	}

	public static class Rolling implements AssemblyStep {
		private final AnimatedRollingMill mill = new AnimatedRollingMill(false);

		@Override
		public int getWidth() {
			return 20;
		}

		@Override
		public void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index) {
			var ms = graphics.pose();
			ms.pushPose();
			ms.translate(0, 51.5f, 0);
			ms.scale(.6f, .6f, .6f);
			mill.draw(graphics, getWidth() / 2, 30);
			ms.popPose();
		}
	}
}
