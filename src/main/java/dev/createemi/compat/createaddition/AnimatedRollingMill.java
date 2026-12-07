package dev.createemi.compat.createaddition;

import com.mojang.math.Axis;
import com.mrh0.createaddition.index.CABlocks;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import dev.createemi.animation.AnimatedKinetics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/**
 * Adapted from Create Crafts &amp; Additions' {@code com.mrh0.createaddition.compat.jei.AnimatedRollingMill}
 * (MIT License, Copyright (c) mrh0) with the JEI dependency removed.
 */
public class AnimatedRollingMill extends AnimatedKinetics {

	private final boolean shadow;

	public AnimatedRollingMill(boolean shadow) {
		this.shadow = shadow;
	}

	public AnimatedRollingMill() {
		this(true);
	}

	@Override
	public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
		var ms = graphics.pose();
		ms.pushPose();
		ms.translate(xOffset, yOffset, 0);
		if (shadow)
			AllGuiTextures.JEI_SHADOW.render(graphics, -16, 13);
		ms.translate(-2, 18, 0);
		ms.mulPose(Axis.XP.rotationDegrees(-22.5f));
		ms.mulPose(Axis.YP.rotationDegrees(22.5f));
		int scale = 22;

		blockElement(shaft(Direction.Axis.Z))
			.rotateBlock(0, 0, -getCurrentAngle())
			.scale(scale)
			.render(graphics);

		blockElement(shaft(Direction.Axis.Z))
			.atLocal(0f, -4f / 16f, 0f)
			.rotateBlock(0, 0, getCurrentAngle())
			.scale(scale)
			.render(graphics);

		blockElement(CABlocks.ROLLING_MILL.getDefaultState())
			.scale(scale)
			.render(graphics);

		ms.popPose();
	}
}
