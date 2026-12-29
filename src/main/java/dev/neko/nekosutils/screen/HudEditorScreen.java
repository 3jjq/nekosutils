package dev.neko.nekosutils.screen;

import dev.neko.nekosutils.config.Setting;
import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.hud.HudWidget;
import dev.neko.nekosutils.hud.HudWidgets;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class HudEditorScreen extends Screen {
	private static final int SNAP = 4;
	private static final int SCALE_STEP = 10;
	/** The size of the x that removes a part. */
	private static final int CROSS = 9;
	private static final int ADD_COLUMNS = 2;

	private final Screen parent;
	private HudWidget selected;
	private HudWidget hovered;
	/** The list of parts to add is open. */
	private boolean adding;
	private boolean dragging;
	private double grabX;
	private double grabY;
	/** Where the dragged widget is lined up, or -1. */
	private int guideX = -1;
	private int guideY = -1;

	public HudEditorScreen(Screen parent) {
		super(Component.literal("Edit HUD Layout"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		List<Setting.Bool> removed = HudWidgets.ALL.stream().flatMap(widget -> widget.switches.stream()).filter(s -> !s.on()).toList();
		adding &= !removed.isEmpty();
		if (adding) {
			int rows = Mth.positiveCeilDiv(removed.size(), ADD_COLUMNS);
			int top = (height - (rows + 1) * 24) / 2;
			for (int i = 0; i < removed.size(); i++) {
				Setting.Bool part = removed.get(i);
				button(Component.literal("+ " + part.name), i % ADD_COLUMNS, ADD_COLUMNS, top + i / ADD_COLUMNS * 24, () -> add(part));
			}
			button(CommonComponents.GUI_BACK, 0, 1, top + rows * 24, () -> showAdding(false));
			return;
		}
		int y = height / 2 - 24;
		button(Component.literal("Add..."), 0, 3, y, () -> showAdding(true)).active = !removed.isEmpty();
		button(Component.literal("Reset Layout"), 1, 3, y, () -> HudWidgets.ALL.forEach(HudWidget::reset));
		button(CommonComponents.GUI_DONE, 2, 3, y, this::onClose);
	}

	/** Places a button in a centered row that has room for this many. */
	private Button button(Component text, int column, int columns, int y, Runnable action) {
		int size = columns == 3 ? 104 : 150;
		return addRenderableWidget(Button.builder(text, button -> action.run())
				.bounds(width / 2 - columns * (size + 2) / 2 + 1 + column * (size + 2), y, size, 20).build());
	}

	private void showAdding(boolean show) {
		adding = show;
		rebuildWidgets();
	}

	private void add(Setting.Bool part) {
		part.set(true);
		Settings.save();
		selected = HudWidgets.ALL.stream().filter(widget -> widget.switches.contains(part)).findFirst().orElse(null);
		rebuildWidgets();
	}

	private void remove(HudWidget widget) {
		widget.remove();
		selected = null;
		hovered = null;
		rebuildWidgets();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		// No blur in a world, so the HUD can be judged against the real view.
		if (minecraft.level == null) {
			super.extractBackground(g, mouseX, mouseY, delta);
		} else {
			g.fill(0, 0, width, height, 0x50000000);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		hovered = dragging ? selected : at(mouseX, mouseY);
		for (HudWidget widget : HudWidgets.ALL) {
			if (!widget.enabled()) {
				continue;
			}
			widget.render(g, true);
			int x = widget.x(width);
			int y = widget.y(height);
			int color = widget == hovered || widget == selected ? 0xFFFFFFFF : 0x80FFFFFF;
			g.outline(x - 1, y - 1, widget.width() + 2, widget.height() + 2, color);
		}
		if (guideX >= 0) {
			g.fill(guideX, 0, guideX + 1, height, 0xFFFFFF55);
		}
		if (guideY >= 0) {
			g.fill(0, guideY, width, guideY + 1, 0xFFFFFF55);
		}
		super.extractRenderState(g, mouseX, mouseY, delta);
		boolean onCross = !dragging && onCross(hovered, mouseX, mouseY);
		if (hovered != null && !dragging) {
			cross(g, crossX(hovered), crossY(hovered), onCross);
		}
		HudWidget named = hovered != null ? hovered : selected;
		String name = named == null ? "Drag to move" : onCross ? "Remove " + named.name : named.name + " (" + named.scale + "%)";
		g.centeredText(font, name, width / 2, 10, -1);
		g.centeredText(font, "Scroll: size, Right click: remove, Shift: no snapping", width / 2, 22, 0xFFA0A0A0);
	}

	private static void cross(GuiGraphicsExtractor g, int x, int y, boolean lit) {
		g.fill(x, y, x + CROSS, y + CROSS, 0xFF000000);
		g.fill(x + 1, y + 1, x + CROSS - 1, y + CROSS - 1, lit ? 0xFFFF5555 : 0xFFAA0000);
		for (int i = 2; i < CROSS - 2; i++) {
			g.fill(x + i, y + i, x + i + 1, y + i + 1, -1);
			g.fill(x + CROSS - 1 - i, y + i, x + CROSS - i, y + i + 1, -1);
		}
	}

	/** The x sits on the top right corner, but never outside the screen. */
	private int crossX(HudWidget widget) {
		return Math.min(widget.x(width) + widget.width() - CROSS / 2, width - CROSS);
	}

	private int crossY(HudWidget widget) {
		return Math.max(widget.y(height) - CROSS / 2, 0);
	}

	private boolean onCross(HudWidget widget, double x, double y) {
		return widget != null && x >= crossX(widget) && x < crossX(widget) + CROSS && y >= crossY(widget) && y < crossY(widget) + CROSS;
	}

	private HudWidget at(double x, double y) {
		// The x reaches past its widget, so it keeps the hover.
		if (hovered != null && hovered.enabled() && onCross(hovered, x, y)) {
			return hovered;
		}
		for (HudWidget widget : HudWidgets.ALL.reversed()) {
			if (!widget.enabled()) {
				continue;
			}
			int left = widget.x(width);
			int top = widget.y(height);
			if (x >= left - 1 && x <= left + widget.width() && y >= top - 1 && y <= top + widget.height()) {
				return widget;
			}
		}
		return null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		boolean left = event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT;
		// The x is drawn over the buttons, so it also gets the click first.
		if (left && onCross(hovered, event.x(), event.y())) {
			remove(hovered);
			return true;
		}
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		selected = at(event.x(), event.y());
		if (selected == null) {
			return false;
		}
		if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			remove(selected);
		} else if (left) {
			dragging = true;
			grabX = event.x() - selected.x(width);
			grabY = event.y() - selected.y(height);
		}
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (!dragging) {
			return super.mouseDragged(event, dragX, dragY);
		}
		int x = (int) Math.round(event.x() - grabX);
		int y = (int) Math.round(event.y() - grabY);
		guideX = -1;
		guideY = -1;
		if (!event.hasShiftDown()) {
			int[] linesX = new int[3 + 2 * HudWidgets.ALL.size()];
			int[] linesY = new int[linesX.length];
			lines(linesX, linesY);
			guideX = snap(x, selected.width(), linesX);
			guideY = snap(y, selected.height(), linesY);
			x = snapped(x, selected.width(), guideX);
			y = snapped(y, selected.height(), guideY);
		}
		selected.moveTo(x, y, width, height);
		return true;
	}

	/** The screen edges and center, and the edges of the other visible widgets. */
	private void lines(int[] linesX, int[] linesY) {
		linesX[1] = width / 2;
		linesX[2] = width;
		linesY[1] = height / 2;
		linesY[2] = height;
		int i = 3;
		for (HudWidget widget : HudWidgets.ALL) {
			if (widget != selected && widget.enabled()) {
				linesX[i] = widget.x(width);
				linesX[i + 1] = widget.x(width) + widget.width();
				linesY[i] = widget.y(height);
				linesY[i + 1] = widget.y(height) + widget.height();
			}
			i += 2;
		}
	}

	/** Returns the closest line that an edge or the center of the widget is near, or -1. */
	private static int snap(int start, int size, int[] lines) {
		int best = -1;
		int distance = SNAP + 1;
		for (int line : lines) {
			int near = Math.abs(snapped(start, size, line) - start);
			if (near < distance) {
				distance = near;
				best = line;
			}
		}
		return best;
	}

	private static int snapped(int start, int size, int line) {
		if (line < 0) {
			return start;
		}
		int byStart = line;
		int byCenter = line - size / 2;
		int byEnd = line - size;
		int best = Math.abs(byStart - start) <= Math.abs(byEnd - start) ? byStart : byEnd;
		return Math.abs(byCenter - start) < Math.abs(best - start) ? byCenter : best;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = false;
		guideX = -1;
		guideY = -1;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		HudWidget widget = at(mouseX, mouseY);
		if (widget == null || scrollY == 0) {
			return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
		}
		widget.scale = Mth.clamp(widget.scale + (scrollY > 0 ? SCALE_STEP : -SCALE_STEP), HudWidget.MIN_SCALE, HudWidget.MAX_SCALE);
		selected = widget;
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (selected != null) {
			int dx = event.key() == GLFW.GLFW_KEY_LEFT ? -1 : event.key() == GLFW.GLFW_KEY_RIGHT ? 1 : 0;
			int dy = event.key() == GLFW.GLFW_KEY_UP ? -1 : event.key() == GLFW.GLFW_KEY_DOWN ? 1 : 0;
			if (dx != 0 || dy != 0) {
				selected.moveTo(selected.x(width) + dx, selected.y(height) + dy, width, height);
				return true;
			}
		}
		return super.keyPressed(event);
	}

	@Override
	public void removed() {
		Settings.save();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
