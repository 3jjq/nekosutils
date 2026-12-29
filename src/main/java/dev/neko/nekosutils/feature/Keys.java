package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.NekosUtils;
import dev.neko.nekosutils.config.Setting;
import dev.neko.nekosutils.config.Settings;
import dev.neko.nekosutils.screen.HudEditorScreen;
import dev.neko.nekosutils.screen.MenuScreen;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Every key starts unbound, so nothing clashes until the player picks a key. */
public final class Keys {
	public static final List<KeyMapping> ALL = new ArrayList<>();
	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(NekosUtils.MOD_ID, "main"));

	public static final KeyMapping MENU = key("menu");
	public static final KeyMapping EDITOR = key("editor");
	public static final KeyMapping ZOOM = key("zoom");
	public static final KeyMapping FULLBRIGHT = key("fullbright");
	public static final KeyMapping HIT_RANGE = key("hit_range");
	public static final KeyMapping NO_SCROLL = key("no_scroll");
	public static final KeyMapping RESET_POPS = key("reset_pops");

	private Keys() {
	}

	private static KeyMapping key(String id) {
		KeyMapping key = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.nekosutils." + id, InputConstants.UNKNOWN.getValue(), CATEGORY));
		ALL.add(key);
		return key;
	}

	/** Loads this class, which registers the keys. The game only accepts them while it starts. */
	public static void register() {
	}

	public static void tick(Minecraft minecraft) {
		while (MENU.consumeClick()) {
			minecraft.gui.setScreen(new MenuScreen(null));
		}
		while (EDITOR.consumeClick()) {
			minecraft.gui.setScreen(new HudEditorScreen(null));
		}
		while (FULLBRIGHT.consumeClick()) {
			toggle(minecraft, Settings.FULLBRIGHT);
		}
		while (HIT_RANGE.consumeClick()) {
			toggle(minecraft, Settings.RANGE_SELF);
		}
		while (NO_SCROLL.consumeClick()) {
			toggle(minecraft, Settings.NO_SCROLL);
		}
		while (RESET_POPS.consumeClick()) {
			TotemPops.clear();
			minecraft.gui.hud.setOverlayMessage(Component.literal("Totem pops reset"), false);
		}
	}

	private static void toggle(Minecraft minecraft, Setting.Bool setting) {
		setting.toggle();
		minecraft.gui.hud.setOverlayMessage(Component.literal(setting.name + ": " + (setting.on() ? "ON" : "OFF")), false);
	}
}
