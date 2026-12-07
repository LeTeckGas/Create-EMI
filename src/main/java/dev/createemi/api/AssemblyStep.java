package dev.createemi.api;

import com.simibubi.create.content.processing.sequenced.SequencedRecipe;

import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.gui.GuiGraphics;

/**
 * One step column inside the sequenced assembly view in EMI (the EMI counterpart of Create's
 * JEI {@code SequencedAssemblySubCategory}).
 * <p>
 * Addons can register their own steps with {@link AssemblySteps#register}.
 */
public interface AssemblyStep {

	/** Width of the column in pixels. Create's own steps use 25. */
	int getWidth();

	/**
	 * Adds slots for the extra ingredients of this step (e.g. the item held by the deployer).
	 * {@code x} is the absolute x position of the column; slot coordinates are absolute.
	 */
	default void addWidgets(WidgetHolder widgets, SequencedRecipe<?> step, int x) {}

	/**
	 * Draws the step's scene. The pose is already translated to the column's left edge.
	 * {@code index} is the position of the step in the sequence, used to stagger animations.
	 */
	void draw(GuiGraphics graphics, SequencedRecipe<?> step, int index);
}
