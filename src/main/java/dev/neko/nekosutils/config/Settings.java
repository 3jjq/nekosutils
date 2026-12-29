package dev.neko.nekosutils.config;

import dev.neko.nekosutils.NekosUtils;
import dev.neko.nekosutils.hud.HudWidget;
import dev.neko.nekosutils.hud.HudWidgets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import net.fabricmc.loader.api.FabricLoader;

public final class Settings {
	public static final List<Setting<?>> ALL = new ArrayList<>();
	static Category category;
	static String section;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nekosutils.json");
	private static final IntFunction<String> PERCENT = v -> v + "%";
	private static final IntFunction<String> WIDTH = v -> v / 10 + "." + v % 10;

	// HUD
	static { at(Category.HUD, "Armor HUD"); }
	public static final Setting.Bool ARMOR = bool("armor", "Armor HUD", "Shows your armor in slots that use your texture pack's hotbar.", true);
	public static final Setting.Bool ARMOR_VERTICAL = bool("armor_vertical", "Vertical", "Stacks the slots on top of each other.", false);
	public static final Setting.Bool ARMOR_EMPTY = bool("armor_empty", "Show Empty Slots", "Keeps a slot for armor pieces you are not wearing.", true);
	public static final Setting.Bool ARMOR_NUMBERS = bool("armor_numbers", "Durability Numbers", "Shows how much durability is left above each slot, in the color of the durability bar.", false);
	public static final Setting.Range ARMOR_WARN = range("armor_warn", "Low Durability Warning", "Shows a warning icon when a piece is at or below this durability. Also used for tools.", 15, 0, 100, v -> v == 0 ? "OFF" : v + "%");

	static { at(Category.HUD, "Item Slots"); }
	public static final Setting.Bool SLOT_BACKGROUND = bool("slot_background", "Slot Background", "Draws hotbar slots behind items on the HUD.", true);
	public static final Setting.Bool TOTEMS = bool("totems", "Totem Count", "Shows how many totems you are carrying.", true);
	public static final Setting.Bool POTIONS = bool("potions", "Potion Count", "Shows how many potions of each type you are carrying.", true);
	public static final Setting.Bool ITEMS = bool("items", "Item Counter", "Shows how many of the chosen items you are carrying.", true);
	public static final Setting.Text ITEM_LIST = text("item_list", "Counted Items", "Item names separated by commas, such as end_crystal, obsidian.", "end_crystal, obsidian, golden_apple, enchanted_golden_apple, ender_pearl, arrow, experience_bottle");
	public static final Setting.Bool COOLDOWNS = bool("cooldowns", "Cooldown Timers", "Shows the seconds left on pearls, wind charges, shields and other items.", true);
	public static final Setting.Bool TOOL = bool("tool", "Tool Durability", "Shows the durability left on the item in your hand.", true);

	static { at(Category.HUD, "Text"); }
	public static final Setting.Bool TEXT_BACKGROUND = bool("text_background", "Text Background", "Draws a dark box behind text on the HUD, like the debug screen.", false);
	public static final Setting.Bool FPS = bool("fps", "FPS", "Shows your frames per second.", true);
	public static final Setting.Bool PING = bool("ping", "Ping", "Shows your connection delay on servers.", true);
	public static final Setting.Bool CLOCK = bool("clock", "Clock", "Shows the real time.", false);
	public static final Setting.Bool MOVEMENT = bool("movement", "Sprint & Sneak Status", "Shows when sprint or sneak is on, and if it is toggled.", true);

	// PvP
	static { at(Category.PVP, "Totem Pops"); }
	public static final Setting.Bool POPS = bool("pops", "Pop Counter", "Shows how many totems a player has used next to their name.", true);
	public static final Setting.Bool POPS_RESET = bool("pops_reset", "Reset on Death", "Clears a player's count when they die, and every count when you die.", true);

	static { at(Category.PVP, "Shield"); }
	public static final Setting.Bool SHIELD_COLORS = bool("shield_colors", "Shield Colors", "Colors a shield while it is being raised and not blocking yet, and your own while it is disabled.", true);
	public static final Setting.Color SHIELD_RAISING = color("shield_raising", "Raising Color", "The color while a shield cannot block yet.", 0xFFD83D);
	public static final Setting.Color SHIELD_DISABLED = color("shield_disabled", "Disabled Color", "The color while your shield is on cooldown.", 0xFF4040);

	static { at(Category.PVP, "Low Health Warning"); }
	public static final Setting.Bool HEALTH = bool("health", "Low Health Warning", "Shows a warning when your health is low.", true);
	public static final Setting.Range HEALTH_LIMIT = range("health_limit", "Warn Below", "The health at which the warning appears.", 8, 1, 20, v -> WIDTH.apply(v * 5) + " hearts");
	public static final Setting.Bool HEALTH_SOUND = bool("health_sound", "Warning Sound", "Plays a quiet sound when you are hurt at low health.", false);

	static { at(Category.PVP, "Crosshair"); }
	public static final Setting.Bool CROSSHAIR = bool("crosshair", "Color in Reach", "Colors the crosshair when a mob or player is in reach. Some servers may not allow this.", false);
	public static final Setting.Color CROSSHAIR_COLOR = color("crosshair_color", "In Reach Color", "The crosshair color when a target is in reach.", 0xFF3030);

	static { at(Category.PVP, "Hit Range"); }
	public static final Setting.Bool RANGE_SELF = bool("range_self", "Your Hit Range", "Draws a circle around you at your attack reach. Some servers may not allow this.", false);
	public static final Setting.Bool RANGE_OTHERS = bool("range_others", "Other Players", "Draws the circle around players you can see. Some servers may not allow this.", false);
	public static final Setting.Color RANGE_COLOR = color("range_color", "Circle Color", "The color of the hit range circle.", 0xFFFFFF);
	public static final Setting.Range RANGE_WIDTH = range("range_width", "Line Width", "How thick the circle is.", 25, 10, 100, WIDTH);

	static { at(Category.PVP, "Hotbar"); }
	public static final Setting.Bool NO_SCROLL = bool("no_scroll", "Disable Scroll Wheel", "Stops the scroll wheel from changing your hotbar slot.", false);

	// Visuals
	static { at(Category.VISUALS, "Being Hurt"); }
	public static final Setting.Range HURT_CAM = range("hurt_cam", "Hurt Camera", "How much the camera shakes when you are hurt.", 100, 0, 200, PERCENT);
	public static final Setting.Bool HEART_BLINK = bool("heart_blink", "Blinking Hearts", "Lets the health bar blink when you are hurt or heal.", true);

	static { at(Category.VISUALS, "Clear View"); }
	public static final Setting.Range FIRE = range("fire", "Fire Height", "How much of the fire you see on screen while burning.", 60, 0, 100, PERCENT);
	public static final Setting.Range SHIELD_HEIGHT = range("shield_height", "Shield Height", "Lowers the shield in your hand.", 80, 0, 100, PERCENT);
	public static final Setting.Range TOTEM_SIZE = range("totem_size", "Totem Pop Size", "The size of the totem animation on your screen.", 50, 0, 100, PERCENT);

	static { at(Category.VISUALS, "Hit Color"); }
	public static final Setting.Bool HIT_COLOR = bool("hit_color", "Custom Hit Color", "Changes the red flash on mobs and players that are hurt.", false);
	public static final Setting.Color HIT_COLOR_COLOR = color("hit_color_color", "Color", "The color of the flash.", 0xFF0000);
	public static final Setting.Range HIT_COLOR_STRENGTH = range("hit_color_strength", "Strength", "How strong the flash is.", 30, 0, 100, PERCENT);

	static { at(Category.VISUALS, "Hitboxes"); }
	public static final Setting.Bool HITBOX = bool("hitbox", "Custom Hitboxes", "Restyles the hitboxes that F3 + B shows.", true);
	public static final Setting.Color HITBOX_COLOR = color("hitbox_color", "Color", "The normal hitbox color.", 0xFFFFFF);
	public static final Setting.Color HITBOX_TARGET = color("hitbox_target", "Target Color", "The hitbox color of whatever your crosshair is on.", 0xFF3030);
	public static final Setting.Range HITBOX_WIDTH = range("hitbox_width", "Line Width", "How thick the lines are.", 25, 10, 100, WIDTH);
	public static final Setting.Bool HITBOX_EYES = bool("hitbox_eyes", "Eye Line", "Shows the line at eye height.", false);
	public static final Setting.Bool HITBOX_LOOK = bool("hitbox_look", "Look Direction", "Shows the arrow for where something is looking.", false);

	// Survival
	static { at(Category.SURVIVAL, "Status Effects"); }
	public static final Setting.Bool EFFECT_TIMERS = bool("effect_timers", "Effect Timers", "Shows the time left on the effect icons.", true);
	public static final Setting.Bool EFFECT_LEVELS = bool("effect_levels", "Effect Levels", "Shows the level on the effect icons.", true);

	static { at(Category.SURVIVAL, "Food"); }
	public static final Setting.Bool SATURATION = bool("saturation", "Saturation", "Outlines the hunger bar with your saturation.", true);
	public static final Setting.Bool FOOD_PREVIEW = bool("food_preview", "Food Preview", "Shows what the food in your hand would fill.", true);
	public static final Setting.Bool FOOD_TOOLTIP = bool("food_tooltip", "Food Tooltips", "Adds hunger and saturation values to food tooltips.", true);

	static { at(Category.SURVIVAL, "Items"); }
	public static final Setting.Bool TOOL_WARNING = bool("tool_warning", "Break Warning", "Shows a message above the hotbar before your tool breaks.", true);
	public static final Setting.Bool SHULKER = bool("shulker", "Shulker Preview", "Shows the slots of a shulker box when you point at it.", true);

	static { at(Category.SURVIVAL, "Location"); }
	public static final Setting.Bool COORDS = bool("coords", "Coordinates", "Shows where you are.", true);
	public static final Setting.Bool COORDS_FACING = bool("coords_facing", "Direction", "Adds the direction you are looking.", true);
	public static final Setting.Bool COORDS_BIOME = bool("coords_biome", "Biome", "Adds the biome you are in.", true);
	public static final Setting.Bool COORDS_NETHER = bool("coords_nether", "Nether Conversion", "Adds the matching position in the Nether or Overworld.", false);
	public static final Setting.Bool DEATH = bool("death", "Death Location", "Tells you in chat where you died. Only you can see it.", true);

	static { at(Category.SURVIVAL, "View"); }
	public static final Setting.Bool FULLBRIGHT = bool("fullbright", "Fullbright", "Lights up dark places.", false);
	public static final Setting.Range ZOOM = range("zoom", "Zoom Level", "How far the zoom key zooms in. Scroll while zooming to change it.", 40, 15, 200, v -> WIDTH.apply(v) + "x");
	public static final Setting.Bool ZOOM_SMOOTH = bool("zoom_smooth", "Smooth Zoom", "Eases in and out of the zoom.", true);

	// General
	static { at(Category.GENERAL, "Chat"); }
	public static final Setting.Range CHAT_HISTORY = range("chat_history", "Chat History", "How many chat lines are kept.", 1000, 100, 10000, v -> v + " lines");
	public static final Setting.Bool TIMESTAMPS = bool("timestamps", "Timestamps", "Adds the time in front of chat messages.", false);

	static { at(Category.GENERAL, "Chat Highlighter"); }
	public static final Setting.Bool HIGHLIGHT_NAME = bool("highlight_name", "Highlight Your Name", "Colors your name when someone else writes it.", true);
	public static final Setting.Text HIGHLIGHT_WORDS = text("highlight_words", "Highlight Words", "More words to color, separated by commas.", "");
	public static final Setting.Color HIGHLIGHT_COLOR = color("highlight_color", "Highlight Color", "The color of highlighted words.", 0xFFFF55);
	public static final Setting.Bool HIGHLIGHT_SOUND = bool("highlight_sound", "Highlight Sound", "Plays a quiet sound for highlighted messages.", false);

	private Settings() {
	}

	private static void at(Category newCategory, String newSection) {
		category = newCategory;
		section = newSection;
	}

	private static Setting.Bool bool(String id, String name, String tip, boolean def) {
		return new Setting.Bool(id, name, tip, def);
	}

	private static Setting.Range range(String id, String name, String tip, int def, int min, int max, IntFunction<String> label) {
		return new Setting.Range(id, name, tip, def, min, max, label);
	}

	private static Setting.Color color(String id, String name, String tip, int def) {
		return new Setting.Color(id, name, tip, def);
	}

	private static Setting.Text text(String id, String name, String tip, String def) {
		return new Setting.Text(id, name, tip, def);
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}
		JsonObject json;
		try {
			json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
		} catch (IOException | RuntimeException e) {
			NekosUtils.LOGGER.error("Could not read {}, using default settings", FILE, e);
			try {
				Files.copy(FILE, FILE.resolveSibling("nekosutils.json.broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
				// The original error above is the one that matters.
			}
			return;
		}
		for (Setting<?> setting : ALL) {
			read(json.get(setting.id), setting.id, setting::load);
		}
		if (json.get("layout") instanceof JsonObject layout) {
			for (HudWidget widget : HudWidgets.ALL) {
				read(layout.get(widget.id), widget.id, widget::load);
			}
		}
	}

	private static void read(JsonElement json, String id, java.util.function.Consumer<JsonElement> loader) {
		if (json == null) {
			return;
		}
		try {
			loader.accept(json);
		} catch (RuntimeException e) {
			NekosUtils.LOGGER.warn("Ignoring the saved value of '{}': {}", id, json);
		}
	}

	public static void save() {
		JsonObject json = new JsonObject();
		ALL.forEach(setting -> json.add(setting.id, setting.save()));
		JsonObject layout = new JsonObject();
		HudWidgets.ALL.forEach(widget -> layout.add(widget.id, widget.save()));
		json.add("layout", layout);
		try {
			// Written next to the real file first, so a crash cannot leave half a file.
			Path temp = FILE.resolveSibling("nekosutils.json.tmp");
			Files.writeString(temp, GSON.toJson(json));
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			NekosUtils.LOGGER.error("Could not save {}", FILE, e);
		}
	}
}
