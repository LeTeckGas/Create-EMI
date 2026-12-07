package dev.createemi.compat.createaddition;

import com.mrh0.createaddition.blocks.tesla_coil.TeslaCoilBlock;
import com.mrh0.createaddition.index.CABlocks;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedKinetics;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/**
 * Adapted from Create Crafts &amp; Additions' {@code com.mrh0.createaddition.compat.jei.AnimatedTeslaCoil}
 * (MIT License, Copyright (c) mrh0) with the JEI dependency removed.
 */
public class AnimatedTeslaCoil extends AnimatedKinetics {

	@Override
	public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
		var ms = graphics.pose();
		ms.pushPose();
		ms.translate(xOffset, yOffset, 0);
		AllGuiTextures.JEI_SHADOW.render(graphics, -16, 13);
		ms.translate(-2, 18, 0);
		int scale = 22;

		GuiGameElement.of(CABlocks.TESLA_COIL.getDefaultState()
				.setValue(TeslaCoilBlock.FACING, Direction.DOWN)
				.setValue(TeslaCoilBlock.POWERED, true))
			.rotateBlock(22.5, 22.5, 0)
			.scale(scale)
			.render(graphics);

		ms.popPose();
	}
}
