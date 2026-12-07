package dev.createemi.devtest;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.runtime.EmiReloadManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Dev-only test, never shipped: when started with -Dcreateemi.screenshotTest=true it opens
 * (or creates) the flat creative world "createemi_test", waits for EMI to load, opens every
 * Create EMI category, saves a screenshot of each to run/screenshots/createemi and quits.
 */
@EventBusSubscriber(modid = "createemi", value = Dist.CLIENT)
public class ScreenshotHarness {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final boolean ENABLED = Boolean.getBoolean("createemi.screenshotTest");
	private static final String WORLD = "createemi_test";
	/** Optional: only screenshot categories whose id contains this text, e.g. -Dcreateemi.screenshotFilter=createaddition */
	private static final String FILTER = System.getProperty("createemi.screenshotFilter", "");

	private static boolean worldRequested = false;
	private static int ticks = 0;
	private static int stage = -1;
	private static int wait = 0;
	private static List<EmiRecipeCategory> categories;

	@SubscribeEvent
	public static void onTick(ClientTickEvent.Post event) {
		if (!ENABLED)
			return;
		Minecraft mc = Minecraft.getInstance();

		if (!worldRequested && mc.level == null
			&& (mc.screen instanceof TitleScreen || mc.screen instanceof AccessibilityOnboardingScreen)) {
			worldRequested = true;
			openOrCreateWorld(mc);
			return;
		}

		if (mc.player == null || !EmiReloadManager.isLoaded())
			return;
		ticks++;
		if (ticks < 100)
			return;

		if (categories == null) {
			categories = new ArrayList<>();
			for (EmiRecipeCategory category : EmiApi.getRecipeManager().getCategories()) {
				if (!category.getId().getNamespace().equals("createemi")
					|| !category.getId().getPath().contains(FILTER))
					continue;
				categories.add(category);
				LOGGER.info("[CreateEMI test] category {} -> {} recipes", category.getId(),
					EmiApi.getRecipeManager().getRecipes(category).size());
			}
			stage = 0;
			wait = 0;
		}

		if (stage < 0)
			return;
		if (stage >= categories.size()) {
			LOGGER.info("[CreateEMI test] done, quitting");
			stage = Integer.MIN_VALUE;
			mc.stop();
			return;
		}

		EmiRecipeCategory category = categories.get(stage);
		if (wait == 0) {
			mc.setScreen(new InventoryScreen(mc.player));
			EmiApi.displayRecipeCategory(category);
		}
		wait++;
		if (wait == 40) {
			File dir = new File(mc.gameDirectory, "screenshots/createemi");
			dir.mkdirs();
			NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget());
			try {
				image.writeToFile(new File(dir, category.getId().getPath().replace('/', '_') + ".png"));
			} catch (Exception e) {
				LOGGER.error("[CreateEMI test] screenshot failed", e);
			} finally {
				image.close();
			}
			LOGGER.info("[CreateEMI test] screenshot {}", category.getId());
			stage++;
			wait = 0;
		}
	}

	private static void openOrCreateWorld(Minecraft mc) {
		if (mc.getLevelSource().levelExists(WORLD)) {
			LOGGER.info("[CreateEMI test] opening test world");
			mc.createWorldOpenFlows().openWorld(WORLD, () -> mc.setScreen(new TitleScreen()));
			return;
		}
		LOGGER.info("[CreateEMI test] creating flat test world");
		LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
			new GameRules(), WorldDataConfiguration.DEFAULT);
		mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0L, false, false),
			registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
				.getHolderOrThrow(WorldPresets.FLAT)
				.value()
				.createWorldDimensions(),
			new TitleScreen());
	}
}
