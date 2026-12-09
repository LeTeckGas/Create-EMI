package dev.createemi.compat;

import java.util.ArrayList;
import java.util.List;

import dev.createemi.emi.CreateEmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import net.neoforged.fml.ModList;

/**
 * Optional integrations for Create addons that only ship JEI categories.
 * <p>
 * Every integration lives in its own package and is only touched (and therefore class-loaded)
 * when its addon is installed. The {@code run} lambdas below must stay lambdas referencing
 * the compat class, so nothing from a missing addon is resolved early.
 */
public final class AddonCompat {

	private record Addon(String modId, Runnable steps, java.util.function.Consumer<EmiRegistry> register) {}

	private static final List<Addon> ADDONS = new ArrayList<>();

	static {
		ADDONS.add(new Addon("createaddition",
			() -> dev.createemi.compat.createaddition.CreateAdditionCompat.registerSteps(),
			r -> dev.createemi.compat.createaddition.CreateAdditionCompat.register(r)));
		ADDONS.add(new Addon("createbigcannons", () -> {},
			r -> dev.createemi.compat.createbigcannons.CreateBigCannonsCompat.register(r)));
		ADDONS.add(new Addon("create_enchantment_industry",
			() -> dev.createemi.compat.cei.CeiCompat.registerSteps(),
			r -> dev.createemi.compat.cei.CeiCompat.register(r)));
		ADDONS.add(new Addon("create_dragons_plus", () -> {}, r -> {
			dev.createemi.compat.cdp.CdpCompat.register(r);
			if (ModList.get().isLoaded("aether"))
				CreateEmiPlugin.safely("create_dragons_plus aether", () -> dev.createemi.compat.cdp.CdpAetherCompat.register(r));
		}));
		ADDONS.add(new Addon("createnuclear", () -> {},
			r -> dev.createemi.compat.createnuclear.CreateNuclearCompat.register(r)));
		ADDONS.add(new Addon("simulated", () -> {},
			r -> dev.createemi.compat.simulated.SimulatedCompat.register(r)));
	}

	private AddonCompat() {}

	/** Mod ids whose JEI categories we replace (their JEMI copies get hidden when JEI is installed). */
	public static List<String> loadedModIds() {
		return ADDONS.stream().map(Addon::modId).filter(ModList.get()::isLoaded).toList();
	}

	/** Registers sequenced assembly step renderers. Must run before sequenced assembly recipes are built. */
	public static void registerSteps() {
		for (Addon addon : ADDONS)
			if (ModList.get().isLoaded(addon.modId()))
				CreateEmiPlugin.safely(addon.modId() + " assembly steps", addon.steps());
	}

	public static void register(EmiRegistry registry) {
		for (Addon addon : ADDONS)
			if (ModList.get().isLoaded(addon.modId()))
				CreateEmiPlugin.safely(addon.modId(), () -> addon.register().accept(registry));
	}
}
