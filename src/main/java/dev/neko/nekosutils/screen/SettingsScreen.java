package dev.neko.nekosutils.screen;

import dev.neko.nekosutils.config.Category;
import dev.neko.nekosutils.config.Setting;
import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.feature.HitColor;
import dev.neko.nekosutils.feature.Keys;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Lists the settings of one category, or of all of them when the category is null. */
public class SettingsScreen extends Screen {
	private static final int HEADER_HEIGHT = 52;

	final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, HEADER_HEIGHT, HeaderAndFooterLayout.DEFAULT_HEADER_AND_FOOTER_HEIGHT);
	/** The key that is waiting for a button press. */
	KeyMapping selectedKey;
	private final Screen parent;
	private final Category category;
	private String query = "";
	private SettingsList list;
	private EditBox search;

	public SettingsScreen(Screen parent, Category category) {
		super(Component.literal(category == null ? "All Settings" : category.title));
		this.parent = parent;
		this.category = category;
	}

	@Override
	protected void init() {
		LinearLayout header = layout.addToHeader(LinearLayout.vertical().spacing(6));
		header.addChild(new StringWidget(title, font), LayoutSettings::alignHorizontallyCenter);
		search = header.addChild(new EditBox(font, 0, 0, 200, 20, Component.literal("Search")), LayoutSettings::alignHorizontallyCenter);
		search.setHint(Component.literal("Search..."));
		search.setValue(query);
		search.setResponder(text -> {
			query = text;
			list.fill(category, text);
		});
		list = layout.addToContents(new SettingsList(this, minecraft));
		list.fill(category, query);
		LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.literal("Reset All"), button -> confirmReset()).build());
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).build());
		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	@Override
	protected void setInitialFocus() {
		if (category == null) {
			setInitialFocus(search);
		}
	}

	@Override
	protected void repositionElements() {
		layout.arrangeElements();
		list.updateSize(width, layout);
	}

	private void confirmReset() {
		String what = category == null ? "every setting and keybind of this mod" : "everything in " + category.title;
		minecraft.gui.setScreen(new ConfirmScreen(yes -> {
			if (yes) {
				Settings.ALL.stream().filter(setting -> category == null || setting.category == category).forEach(SettingsScreen::reset);
				if (category == null || category == Category.KEYS) {
					Keys.ALL.forEach(key -> key.setKey(key.getDefaultKey()));
					KeyMapping.resetMapping();
				}
				save();
			}
			minecraft.gui.setScreen(this);
		}, Component.literal("Reset Settings"), Component.literal("This resets " + what + " to the default. The HUD layout stays.")));
	}

	static <T> void reset(Setting<T> setting) {
		setting.set(setting.def);
	}

	void save() {
		Settings.save();
		HitColor.apply();
		minecraft.options.save();
	}

	@Override
	public void removed() {
		save();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}

	private void bind(InputConstants.Key key) {
		selectedKey.setKey(key);
		selectedKey = null;
		KeyMapping.resetMapping();
		list.refresh();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (selectedKey != null) {
			bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (selectedKey != null) {
			bind(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
			return true;
		}
		return super.keyPressed(event);
	}

	/** Debug keys only work together with F3, so they do not clash. */
	static List<KeyMapping> conflicts(KeyMapping key, KeyMapping[] all) {
		return key.isUnbound() ? List.of() : java.util.Arrays.stream(all).filter(other -> other != key
				&& other.getCategory() != KeyMapping.Category.DEBUG && key.same(other)).toList();
	}
}
