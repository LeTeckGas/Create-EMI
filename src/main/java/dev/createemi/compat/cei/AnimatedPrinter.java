/*
 * Adapted from Create: Enchantment Industry's JEI integration
 * (plus.dragons.createenchantmentindustry.integration.jei), Copyright (C) 2025 DragonsPlus.
 * Modifications (port to EMI) Copyright (C) 2026 LeTeckGas.
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This file is free software: you can redistribute it and/or modify it under the terms of the
 * GNU Lesser General Public License as published by the Free Software Foundation, either
 * version 3 of the License, or (at your option) any later version. See LICENSE-LGPL.txt.
 * This file is distributed WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package dev.createemi.compat.cei;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;

import dev.createemi.animation.AnimatedKinetics;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.neoforged.neoforge.fluids.FluidStack;
import plus.dragons.createenchantmentindustry.client.model.CEIPartialModels;
import plus.dragons.createenchantmentindustry.common.fluids.printer.PrinterRenderer;
import plus.dragons.createenchantmentindustry.common.registry.CEIBlocks;

public class AnimatedPrinter extends AnimatedKinetics {

	private FluidStack fluid = FluidStack.EMPTY;

	public AnimatedPrinter withFluid(FluidStack fluid) {
		this.fluid = fluid;
		return this;
	}

	@Override
	public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
		PoseStack ms = graphics.pose();
		ms.pushPose();
		ms.translate(xOffset, yOffset, 100);
		ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
		ms.mulPose(Axis.YP.rotationDegrees(22.5f));
		int scale = 20;

		blockElement(CEIBlocks.PRINTER.getDefaultState())
			.scale(scale)
			.render(graphics);

		float cycle = (AnimationTickHolder.getRenderTime() - offset * 8) % 30;
		float progress = cycle < 20 ? -PrinterRenderer.getProgress(cycle / 20f * 50f) : 0;
		progress *= scale;

		ms.pushPose();
		ms.translate(0, 3 * progress / 32f, 0);
		blockElement(CEIPartialModels.PRINTER_NOZZLE_TOP)
			.scale(scale)
			.render(graphics);
		ms.translate(0, 3 * progress / 32f, 0);
		blockElement(CEIPartialModels.PRINTER_NOZZLE_BOTTOM)
			.scale(scale)
			.render(graphics);
		ms.popPose();

		ms.pushPose();
		ms.translate(0, -progress / 2f, 0);
		blockElement(CEIPartialModels.PRINTER_PISTON)
			.scale(scale)
			.render(graphics);
		ms.popPose();

		blockElement(AllBlocks.DEPOT.getDefaultState())
			.atLocal(0, 2, 0)
			.scale(scale)
			.render(graphics);

		if (fluid.isEmpty()) {
			ms.popPose();
			return;
		}

		AnimatedKinetics.DEFAULT_LIGHTING.applyLighting();
		ms.pushPose();
		UIRenderHelper.flipForGuiRender(ms);
		ms.scale(16, 16, 16);
		float from = 3f / 16f;
		float to = 17f / 16f;
		NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid,
			from, from, from,
			to, to, to,
			graphics.bufferSource(), ms, LightTexture.FULL_BRIGHT,
			false, true);
		ms.popPose();
		graphics.flush();
		Lighting.setupFor3DItems();

		ms.popPose();
	}
}
