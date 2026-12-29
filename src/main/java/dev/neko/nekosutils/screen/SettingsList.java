package dev.neko.nekosutils.screen;

import dev.neko.nekosutils.config.Category;
import dev.neko.nekosutils.config.Setting;
import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.feature.Keys;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

/** Rows with a name, a control and a reset button, like the vanilla keybind list. */
class SettingsList extends ContainerObjectSelectionList<SettingsList.Row> {
	private static final int WIDGET_WIDTH = 110;
	private static final int RESET_WIDTH = 50;
	private static final int TEXT_LIMIT = 1000;

	private final SettingsScreen screen;

	SettingsList(SettingsScreen screen, Minecraft minecraft) {
		super(minecraft, screen.width, screen.layout.getContentHeight(), screen.layout.getHeaderHeight(), 22);
		this.screen = screen;
	}

	void fill(Category category, String query) {
		clearEntries();
		setScrollAmount(0);
		String wanted = query.strip().toLowerCase(Locale.ROOT);
		String heading = null;
		for (Setting<?> setting : Settings.ALL) {
			String text = setting.category.title + " " + setting.section + " " + setting.name + " " + setting.tip;
			if (category != null && setting.category != category || !text.toLowerCase(Locale.ROOT).contains(wanted)) {
				continue;
			}
			String title = category == null ? setting.category.title + ": " + setting.section : setting.section;
			if (!title.equals(heading)) {
				heading = title;
				addEntry(new Heading(Component.literal(title)));
			}
			addEntry(new SettingRow<>(setting));
		}
		if (category == null || category == Category.KEYS) {
			boolean first = true;
			for (KeyMapping key : Keys.ALL) {
				Component name = Component.translatable(key.getName());
				if (!("keybinds " + name.getString()).toLowerCase(Locale.ROOT).contains(wanted)) {
					continue;
				}
				if (first && category == null) {
					addEntry(new Heading(Component.literal(Category.KEYS.title)));
				}
				first = false;
				addEntry(new KeyRow(key, name));
			}
		}
		if (children().isEmpty()) {
			addEntry(new Heading(Component.literal("Nothing found")));
		}
	}

	void refresh() {
		children().forEach(Row::refresh);
	}

	@Override
	public int getRowWidth() {
		return 340;
	}

	abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
		void refresh() {
		}
	}

	private class Heading extends Row {
		private final StringWidget text;

		Heading(Component title) {
			text = new StringWidget(title.copy().withStyle(ChatFormatting.YELLOW), minecraft.font);
		}

		@Override
		public void extractContent(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean hovered, float delta) {
			text.setPosition(SettingsList.this.getX() + (SettingsList.this.width - text.getWidth()) / 2, getContentBottom() - text.getHeight() - 1);
			text.extractRenderState(g, mouseX, mouseY, delta);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of();
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(text);
		}
	}

	private abstract class ControlRow extends Row {
		final Component name;
		AbstractWidget control;
		Button reset;

		ControlRow(Component name) {
			this.name = name;
		}

		@Override
		public void extractContent(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean hovered, float delta) {
			int y = getContentYMiddle() - 10;
			reset.setPosition(scrollBarX() - RESET_WIDTH - 10, y);
			control.setPosition(reset.getX() - 5 - WIDGET_WIDTH, y);
			reset.extractRenderState(g, mouseX, mouseY, delta);
			control.extractRenderState(g, mouseX, mouseY, delta);
			g.text(minecraft.font, name, getContentX(), getContentYMiddle() - 4, -1);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of(control, reset);
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(control, reset);
		}
	}

	private class SettingRow<T> extends ControlRow {
		private final Setting<T> setting;

		SettingRow(Setting<T> setting) {
			super(Component.literal(setting.name));
			this.setting = setting;
			reset = Button.builder(Component.translatable("controls.reset"), button -> {
				SettingsScreen.reset(setting);
				build();
				setFocused(null);
			}).width(RESET_WIDTH).build();
			build();
		}

		private void build() {
			control = switch (setting) {
				case Setting.Bool bool -> CycleButton.onOffBuilder(bool.get()).displayOnlyValue()
						.create(0, 0, WIDGET_WIDTH, 20, name, (button, on) -> change(() -> bool.set(on)));
				case Setting.Range range -> new Slider(range.min, range.max, range.get(), range.label, value -> change(() -> range.set(value)));
				case Setting.Color color -> Button.builder(Component.literal(color.hex()),
						button -> minecraft.gui.setScreen(new ColorScreen(screen, color))).width(WIDGET_WIDTH).build();
				case Setting.Text text -> {
					EditBox box = new EditBox(minecraft.font, WIDGET_WIDTH, 20, name);
					box.setMaxLength(TEXT_LIMIT);
					box.setValue(text.get());
					box.moveCursorToStart(false);
					box.setResponder(value -> change(() -> text.set(value)));
					yield box;
				}
			};
			control.setTooltip(Tooltip.create(Component.literal(setting.tip)));
			reset.active = !setting.isDefault();
		}

		private void change(Runnable action) {
			action.run();
			reset.active = !setting.isDefault();
		}

		@Override
		public void extractContent(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean hovered, float delta) {
			super.extractContent(g, mouseX, mouseY, hovered, delta);
			if (setting instanceof Setting.Color color) {
				int x = control.getX() - 18;
				int y = control.getY() + 3;
				g.fill(x, y, x + 14, y + 14, 0xFF000000);
				g.fill(x + 1, y + 1, x + 13, y + 13, color.opaque());
			}
		}
	}

	private class KeyRow extends ControlRow {
		private final KeyMapping key;

		KeyRow(KeyMapping key, Component name) {
			super(name);
			this.key = key;
			control = Button.builder(name, button -> {
				screen.selectedKey = key;
				SettingsList.this.refresh();
			}).width(WIDGET_WIDTH).build();
			reset = Button.builder(Component.translatable("controls.reset"), button -> {
				key.setKey(key.getDefaultKey());
				KeyMapping.resetMapping();
				SettingsList.this.refresh();
			}).width(RESET_WIDTH).build();
			refresh();
		}

		@Override
		void refresh() {
			Component label = key.getTranslatedKeyMessage();
			List<KeyMapping> conflicts = SettingsScreen.conflicts(key, minecraft.options.keyMappings);
			if (screen.selectedKey == key) {
				label = Component.literal("> ").append(label.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE)).append(" <")
						.withStyle(ChatFormatting.YELLOW);
			} else if (!conflicts.isEmpty()) {
				label = Component.literal("[ ").append(label.copy().withStyle(ChatFormatting.WHITE)).append(" ]").withStyle(ChatFormatting.YELLOW);
			}
			control.setMessage(label);
			control.setTooltip(conflicts.isEmpty() ? null : Tooltip.create(Component.translatable("controls.keybinds.duplicateKeybinds",
					conflicts.stream().map(other -> Component.translatable(other.getName()).getString()).collect(Collectors.joining(", ")))));
			reset.active = !key.isDefault();
		}
	}

	static class Slider extends AbstractSliderButton {
		private final int min;
		private final int max;
		private final IntFunction<String> label;
		private final IntConsumer changed;

		Slider(int min, int max, int value, IntFunction<String> label, IntConsumer changed) {
			super(0, 0, WIDGET_WIDTH, 20, Component.empty(), (value - min) / (double) (max - min));
			this.min = min;
			this.max = max;
			this.label = label;
			this.changed = changed;
			updateMessage();
		}

		void setAmount(int amount) {
			value = (amount - min) / (double) (max - min);
			updateMessage();
		}

		private int amount() {
			return (int) Math.round(min + value * (max - min));
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(label.apply(amount())));
		}

		@Override
		protected void applyValue() {
			changed.accept(amount());
		}
	}
}
