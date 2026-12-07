package dev.createemi.emi;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.SlotWidget;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A slot that renders its stack scaled down. Used by mechanical crafting recipes that are
 * too large to fit with full size slots (Create's JEI category does the same).
 * x/y is the position of the item itself; the hit box covers the scaled item.
 */
public class ScaledSlotWidget extends SlotWidget {

	private final float scale;
	private final int size;

	public ScaledSlotWidget(EmiIngredient stack, int x, int y, float scale) {
		super(stack, x, y);
		this.scale = scale;
		this.size = Math.max(4, Math.round(16 * scale));
		drawBack(false);
	}

	@Override
	public Bounds getBounds() {
		return new Bounds(x, y, size, size);
	}

	@Override
	public void drawStack(GuiGraphics draw, int mouseX, int mouseY, float delta) {
		PoseStack ms = draw.pose();
		ms.pushPose();
		ms.translate(x, y, 0);
		ms.scale(scale, scale, 1);
		getStack().render(draw, 0, 0, delta);
		ms.popPose();
	}

	@Override
	public void drawSlotHighlight(GuiGraphics draw, Bounds bounds) {
		draw.fill(bounds.x(), bounds.y(), bounds.right(), bounds.bottom(), 200, 0x80FFFFFF);
	}
}
