package dev.neko.nekosutils.screen;

import dev.neko.nekosutils.config.Category;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** The first page, laid out like the vanilla options screen. */
public class MenuScreen extends Screen {
	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

	public MenuScreen(Screen parent) {
		super(Component.literal("Nekos Utils"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		layout.addTitleHeader(title, font);
		GridLayout grid = new GridLayout();
		grid.defaultCellSetting().paddingHorizontal(4).paddingBottom(4).alignHorizontallyCenter();
		GridLayout.RowHelper rows = grid.createRowHelper(2);
		rows.addChild(open("Edit HUD Layout...", () -> new HudEditorScreen(this)));
		rows.addChild(open("Search All Settings...", () -> new SettingsScreen(this, null)));
		for (Category category : Category.values()) {
			rows.addChild(open(category.title + "...", () -> new SettingsScreen(this, category)));
		}
		layout.addToContents(grid);
		layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	private Button open(String name, Supplier<Screen> screen) {
		return Button.builder(Component.literal(name), button -> minecraft.gui.setScreen(screen.get())).build();
	}

	@Override
	protected void repositionElements() {
		layout.arrangeElements();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
