package dev.createemi.emi;

import java.util.function.Supplier;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.createemi.CreateEmi;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * A Create recipe category for EMI. Uses Create's own translation keys ({@code create.recipe.<name>}).
 */
public class CreateEmiCategory extends EmiRecipeCategory {

	private final Component name;

	public CreateEmiCategory(String name, EmiRenderable icon) {
		this(name, Component.translatable("create.recipe." + name), icon);
	}

	public CreateEmiCategory(String name, Component displayName, EmiRenderable icon) {
		super(CreateEmi.id(name), icon);
		this.name = displayName;
	}

	@Override
	public Component getName() {
		return name;
	}

	public static EmiRenderable itemIcon(ItemLike item) {
		Supplier<ItemStack> stack = () -> new ItemStack(item);
		return (graphics, x, y, delta) -> graphics.renderItem(stack.get(), x, y);
	}

	/** Same look as Create's JEI DoubleItemIcon: a big item with a small one in the lower right corner. */
	public static EmiRenderable doubleItemIcon(ItemLike primary, ItemLike secondary) {
		ItemStack a = new ItemStack(primary);
		ItemStack b = new ItemStack(secondary);
		return (graphics, x, y, delta) -> {
			PoseStack ms = graphics.pose();
			ms.pushPose();
			ms.translate(x, y, 0);
			ms.pushPose();
			ms.translate(1, 1, 0);
			GuiGameElement.of(a).render(graphics);
			ms.popPose();
			ms.pushPose();
			ms.translate(10, 10, 100);
			ms.scale(.5f, .5f, .5f);
			GuiGameElement.of(b).render(graphics);
			ms.popPose();
			ms.popPose();
		};
	}
}
