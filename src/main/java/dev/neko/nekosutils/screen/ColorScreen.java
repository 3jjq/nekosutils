package dev.neko.nekosutils.screen;

import dev.neko.nekosutils.config.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

class ColorScreen extends Screen {
	private static final int WIDTH = 200;
	private static final int PREVIEW_HEIGHT = 24;

	private final Screen parent;
	private final Setting.Color setting;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
	private final List<SettingsList.Slider> sliders = new ArrayList<>();
	private SpacerElement preview;
	private EditBox hex;

	ColorScreen(Screen parent, Setting.Color setting) {
		super(Component.literal(setting.section + ": " + setting.name));
		this.parent = parent;
		this.setting = setting;
	}

	@Override
	protected void init() {
		layout.addTitleHeader(title, font);
		LinearLayout column = layout.addToContents(LinearLayout.vertical().spacing(6));
		preview = column.addChild(new SpacerElement(WIDTH, PREVIEW_HEIGHT));
		sliders.clear();
		sliders.add(column.addChild(channel("Red", 16)));
		sliders.add(column.addChild(channel("Green", 8)));
		sliders.add(column.addChild(channel("Blue", 0)));
		hex = column.addChild(new EditBox(font, WIDTH, 20, Component.literal("Color code")));
		hex.setMaxLength(7);
		hex.setValue(setting.hex());
		hex.setResponder(text -> {
			Integer color = Setting.Color.parse(text);
			hex.setTextColor(color == null ? 0xFFFF5555 : 0xFFE0E0E0);
			if (color != null && !color.equals(setting.get())) {
				setting.set(color);
				moveSliders();
			}
		});
		LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.translatable("controls.reset"), button -> {
			SettingsScreen.reset(setting);
			moveSliders();
			hex.setValue(setting.hex());
		}).build());
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).build());
		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	private SettingsList.Slider channel(String name, int shift) {
		SettingsList.Slider slider = new SettingsList.Slider(0, 255, setting.get() >> shift & 255, value -> name + ": " + value, value -> {
			setting.set(setting.get() & ~(255 << shift) | value << shift);
			hex.setValue(setting.hex());
		});
		slider.setWidth(WIDTH);
		return slider;
	}

	private void moveSliders() {
		for (int i = 0; i < 3; i++) {
			sliders.get(i).setAmount(setting.get() >> 16 - 8 * i & 255);
		}
	}

	@Override
	protected void repositionElements() {
		layout.arrangeElements();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		int x = preview.getX();
		int y = preview.getY();
		g.fill(x, y, x + WIDTH, y + PREVIEW_HEIGHT, 0xFF000000);
		g.fill(x + 1, y + 1, x + WIDTH - 1, y + PREVIEW_HEIGHT - 1, setting.opaque());
	}

	@Override
	public void onClose() {
		// Going back to the settings screen rebuilds it, and leaving that one saves.
		minecraft.gui.setScreen(parent);
	}
}
