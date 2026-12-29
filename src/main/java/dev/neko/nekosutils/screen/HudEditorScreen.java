package dev.neko.nekosutils.screen;

import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.hud.HudWidget;
import dev.neko.nekosutils.hud.HudWidgets;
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

	private final Screen parent;
	private HudWidget selected;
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
		addRenderableWidget(Button.builder(Component.literal("Reset Layout"), button -> HudWidgets.ALL.forEach(HudWidget::reset))
				.bounds(width / 2 - 104, height / 2 - 24, 100, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
				.bounds(width / 2 + 4, height / 2 - 24, 100, 20).build());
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
		HudWidget hovered = dragging ? selected : at(mouseX, mouseY);
		for (HudWidget widget : HudWidgets.ALL) {
			widget.render(g, true);
			int x = widget.x(width);
			int y = widget.y(height);
			if (!widget.enabled()) {
				g.fill(x, y, x + widget.width(), y + widget.height(), 0xB0000000);
			}
			int color = widget == hovered || widget == selected ? 0xFFFFFFFF : widget.enabled() ? 0x80FFFFFF : 0x80FF5555;
			g.outline(x - 1, y - 1, widget.width() + 2, widget.height() + 2, color);
		}
		if (guideX >= 0) {
			g.fill(guideX, 0, guideX + 1, height, 0xFFFFFF55);
		}
		if (guideY >= 0) {
			g.fill(0, guideY, width, guideY + 1, 0xFFFFFF55);
		}
		super.extractRenderState(g, mouseX, mouseY, delta);
		HudWidget named = hovered != null ? hovered : selected;
		String name = named == null ? "Drag to move" : named.name + " (" + named.scale + "%" + (named.enabled() ? ")" : ", hidden)");
		g.centeredText(font, name, width / 2, 10, -1);
		g.centeredText(font, "Scroll: size, Right click: show or hide, Shift: no snapping", width / 2, 22, 0xFFA0A0A0);
	}

	private HudWidget at(double x, double y) {
		for (HudWidget widget : HudWidgets.ALL.reversed()) {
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
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		selected = at(event.x(), event.y());
		if (selected == null) {
			return false;
		}
		if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			selected.toggle();
		} else if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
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
