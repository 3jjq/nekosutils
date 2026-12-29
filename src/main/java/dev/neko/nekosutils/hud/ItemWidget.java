package dev.neko.nekosutils.hud;

import dev.neko.nekosutils.config.Setting;
import dev.neko.nekosutils.config.Settings;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

/** A row of items drawn with the hotbar texture, so it follows whatever texture pack is in use. */
public final class ItemWidget extends HudWidget {
	private static final Identifier HOTBAR = Identifier.withDefaultNamespace("hud/hotbar");
	private static final Identifier WARNING = Identifier.withDefaultNamespace("icon/unseen_notification");
	private static final int HOTBAR_WIDTH = 182;
	private static final int HOTBAR_HEIGHT = 22;
	private static final int SLOT = 20;
	/** The hotbar texture has nine slots to cut from. */
	private static final int MAX_CELLS = 9;
	/** The space above the slots for a line of durability numbers. */
	private static final int NUMBERS = 9;

	/** Text may be null. A cell with an empty stack is an empty slot. */
	public record Cell(ItemStack stack, String text, int color, boolean warn) {
		public Cell(ItemStack stack, String text) {
			this(stack, text, -1, false);
		}
	}

	private final Function<LocalPlayer, List<Cell>> source;
	/** Items cannot be created yet when the game is still starting. */
	private final Supplier<List<Cell>> sample;
	private List<Cell> cells = List.of();
	private int cellsTick = -1;

	public ItemWidget(String id, String name, float anchorX, float anchorY, int x, int y, Setting.Bool enabled,
			Function<LocalPlayer, List<Cell>> source, Supplier<List<Cell>> sample) {
		super(id, name, anchorX, anchorY, x, y, List.of(enabled));
		this.source = source;
		this.sample = sample;
	}

	private boolean vertical() {
		return outside() && Settings.ARMOR_VERTICAL.on();
	}

	/** Armor has its numbers outside of the slots. */
	private boolean outside() {
		return switches.contains(Settings.ARMOR);
	}

	@Override
	protected void update(boolean preview) {
		if (MC.player != null && (preview || MC.player.tickCount != cellsTick)) {
			cellsTick = MC.player.tickCount;
			cells = source.apply(MC.player);
			if (cells.size() > MAX_CELLS) {
				cells = cells.subList(0, MAX_CELLS);
			}
		}
		if (preview && (MC.player == null || cells.isEmpty())) {
			cells = sample.get();
			cellsTick = -1;
		}
	}

	@Override
	protected int contentWidth() {
		return cells.isEmpty() ? 0 : vertical() ? HOTBAR_HEIGHT + besideWidth() : cells.size() * SLOT + 2;
	}

	@Override
	protected int contentHeight() {
		return vertical() ? cells.size() * SLOT + 2 : HOTBAR_HEIGHT + aboveHeight();
	}

	private int aboveHeight() {
		return outside() && cells.stream().anyMatch(cell -> cell.text != null) ? NUMBERS : 0;
	}

	/** Stacked slots have no room above them, so their numbers go next to them. */
	private int besideWidth() {
		return cells.stream().filter(cell -> cell.text != null).mapToInt(cell -> MC.font.width(cell.text) + 2).max().orElse(0);
	}

	@Override
	protected void draw(GuiGraphicsExtractor g) {
		int count = cells.size();
		boolean numbersLeft = vertical() && anchorX > 0.5F;
		g.pose().pushMatrix();
		g.pose().translate(numbersLeft ? besideWidth() : 0, vertical() ? 0 : aboveHeight());
		if (Settings.SLOT_BACKGROUND.on()) {
			if (vertical()) {
				for (int i = 0; i < count; i++) {
					int height = i == count - 1 ? HOTBAR_HEIGHT : HOTBAR_HEIGHT - 1;
					slots(g, i * SLOT, 1, height);
				}
			} else {
				slots(g, 0, count, HOTBAR_HEIGHT);
			}
		}
		for (int i = 0; i < count; i++) {
			int x = vertical() ? 3 : 3 + i * SLOT;
			int y = vertical() ? 3 + i * SLOT : 3;
			Cell cell = cells.get(i);
			cell(g, cell, x, y, !outside());
			if (outside() && cell.text != null) {
				int width = MC.font.width(cell.text);
				int textX = !vertical() ? x + 8 - width / 2 : numbersLeft ? -width - 1 : HOTBAR_HEIGHT + 2;
				g.text(MC.font, cell.text, textX, vertical() ? y + 4 : -NUMBERS, cell.color);
			}
		}
		g.pose().popMatrix();
	}

	private static void slots(GuiGraphicsExtractor g, int y, int count, int height) {
		int width = count * SLOT + 1;
		g.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR, HOTBAR_WIDTH, HOTBAR_HEIGHT, 0, 0, 0, y, width, height);
		g.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR, HOTBAR_WIDTH, HOTBAR_HEIGHT, HOTBAR_WIDTH - 1, 0, width, y, 1, height);
	}

	private static void cell(GuiGraphicsExtractor g, Cell cell, int x, int y, boolean text) {
		if (cell.stack.isEmpty()) {
			return;
		}
		g.item(cell.stack, x, y);
		// The empty text hides the stack size; the bar and cooldown are still drawn.
		g.itemDecorations(MC.font, cell.stack, x, y, "");
		if (text && cell.text != null) {
			int width = MC.font.width(cell.text);
			// Long texts are drawn small to stay inside the slot, and above the durability bar if there is one.
			float size = width > 14 ? 0.5F : 1;
			int bottom = cell.stack.isBarVisible() ? 13 : 17;
			g.pose().pushMatrix();
			g.pose().translate(x + 17 - width * size, y + bottom - 8 * size);
			g.pose().scale(size, size);
			g.text(MC.font, cell.text, 0, 0, cell.color);
			g.pose().popMatrix();
		}
		if (cell.warn && Util.getMillis() / 500 % 2 == 0) {
			g.blitSprite(RenderPipelines.GUI_TEXTURED, WARNING, x + 9, y - 4, 10, 10);
		}
	}
}
