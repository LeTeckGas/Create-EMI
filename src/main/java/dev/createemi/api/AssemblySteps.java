package dev.createemi.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;

import dev.createemi.emi.assembly.BuiltinAssemblySteps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Registry of {@link AssemblyStep}s, keyed by the recipe serializer id of the step
 * (for example {@code create:pressing}).
 * <p>
 * Steps without a registered renderer fall back to Create's built-in steps when the recipe
 * extends one of Create's step recipes, and otherwise to a generic step that shows the
 * required machine and the extra ingredients.
 */
public final class AssemblySteps {

	private static final Map<ResourceLocation, Supplier<AssemblyStep>> FACTORIES = new ConcurrentHashMap<>();
	private static final Map<ResourceLocation, AssemblyStep> CACHE = new ConcurrentHashMap<>();

	private AssemblySteps() {}

	public static void register(ResourceLocation serializerId, Supplier<AssemblyStep> factory) {
		FACTORIES.put(serializerId, factory);
		CACHE.remove(serializerId);
	}

	public static AssemblyStep get(SequencedRecipe<?> step) {
		ResourceLocation key = BuiltInRegistries.RECIPE_SERIALIZER.getKey(step.getRecipe().getSerializer());
		if (key == null)
			return resolve(step, null);
		return CACHE.computeIfAbsent(key, k -> resolve(step, k));
	}

	private static AssemblyStep resolve(SequencedRecipe<?> step, ResourceLocation key) {
		if (key != null) {
			Supplier<AssemblyStep> factory = FACTORIES.get(key);
			if (factory != null)
				return factory.get();
		}
		Object recipe = step.getRecipe();
		if (recipe instanceof PressingRecipe)
			return new BuiltinAssemblySteps.Pressing();
		if (recipe instanceof FillingRecipe)
			return new BuiltinAssemblySteps.Spouting();
		if (recipe instanceof DeployerApplicationRecipe)
			return new BuiltinAssemblySteps.Deploying();
		if (recipe instanceof CuttingRecipe)
			return new BuiltinAssemblySteps.Cutting();
		return new BuiltinAssemblySteps.Generic();
	}
}
