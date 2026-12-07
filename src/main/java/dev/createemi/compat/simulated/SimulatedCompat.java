package dev.createemi.compat.simulated;

import dev.createemi.emi.CreateEmiPlugin;
import dev.createemi.emi.EmiCrafting;
import dev.emi.emi.api.EmiRegistry;
import dev.simulated_team.simulated.neoforge.compat.jei.PortableEngineDyeingRecipeMaker;

/**
 * Create: Simulated (part of Create Aeronautics, modid {@code simulated}). It hands its portable engine
 * dyeing recipes only to JEI; this adds them to EMI's crafting category. Only loaded when that mod is installed.
 */
public final class SimulatedCompat {

	private SimulatedCompat() {}

	public static void register(EmiRegistry registry) {
		PortableEngineDyeingRecipeMaker.createRecipes().forEach(h ->
			registry.addRecipe(EmiCrafting.of(h.value(), CreateEmiPlugin.synthetic("crafting", h.id()))));
	}
}
