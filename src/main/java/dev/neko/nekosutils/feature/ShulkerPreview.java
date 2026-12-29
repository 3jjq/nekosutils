package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public record ShulkerPreview(ShulkerPreview.Data data) implements ClientTooltipComponent {
	private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");
	private static final int COLUMNS = 9;
	private static final int ROWS = 3;
	private static final int SIZE = 18;

	public record Data(NonNullList<ItemStack> items) implements TooltipComponent {
	}

	public static Optional<TooltipComponent> of(ItemStack stack) {
		ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
		if (contents == null || contents.equals(ItemContainerContents.EMPTY) || !Settings.SHULKER.on()
				|| !(stack.getItem() instanceof BlockItem block && block.getBlock() instanceof ShulkerBoxBlock)) {
			return Optional.empty();
		}
		NonNullList<ItemStack> items = NonNullList.withSize(COLUMNS * ROWS, ItemStack.EMPTY);
		contents.copyInto(items);
		return Optional.of(new Data(items));
	}

	@Override
	public int getHeight(Font font) {
		return ROWS * SIZE + 2;
	}

	@Override
	public int getWidth(Font font) {
		return COLUMNS * SIZE;
	}

	@Override
	public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor g) {
		for (int i = 0; i < data.items.size(); i++) {
			int slotX = x + i % COLUMNS * SIZE;
			int slotY = y + i / COLUMNS * SIZE;
			g.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, slotX, slotY, SIZE, SIZE);
			ItemStack stack = data.items.get(i);
			g.item(stack, slotX + 1, slotY + 1);
			g.itemDecorations(font, stack, slotX + 1, slotY + 1);
		}
	}
}
