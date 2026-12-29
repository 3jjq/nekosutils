package dev.neko.nekosutils.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.function.IntFunction;

/** One option in the settings menu. The menu, search and save file are all built from these. */
public abstract sealed class Setting<T> {
	public final String id;
	public final Category category;
	public final String section;
	public final String name;
	public final String tip;
	public final T def;
	protected T value;

	protected Setting(String id, String name, String tip, T def) {
		this.id = id;
		this.category = Settings.category;
		this.section = Settings.section;
		this.name = name;
		this.tip = tip;
		this.def = def;
		this.value = def;
		Settings.ALL.add(this);
	}

	public T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	public boolean isDefault() {
		return value.equals(def);
	}

	public abstract JsonElement save();

	/** Throws on a wrong type; the caller then keeps the default. */
	public abstract void load(JsonElement json);

	public static final class Bool extends Setting<Boolean> {
		Bool(String id, String name, String tip, boolean def) {
			super(id, name, tip, def);
		}

		public boolean on() {
			return value;
		}

		public void toggle() {
			set(!value);
			Settings.save();
		}

		@Override
		public JsonElement save() {
			return new JsonPrimitive(value);
		}

		@Override
		public void load(JsonElement json) {
			value = json.getAsBoolean();
		}
	}

	public static final class Range extends Setting<Integer> {
		public final int min;
		public final int max;
		public final IntFunction<String> label;

		Range(String id, String name, String tip, int def, int min, int max, IntFunction<String> label) {
			super(id, name, tip, def);
			this.min = min;
			this.max = max;
			this.label = label;
		}

		@Override
		public void set(Integer value) {
			super.set(Math.clamp(value, min, max));
		}

		@Override
		public JsonElement save() {
			return new JsonPrimitive(value);
		}

		@Override
		public void load(JsonElement json) {
			set(json.getAsInt());
		}
	}

	/** A color without alpha, 0xRRGGBB. */
	public static final class Color extends Setting<Integer> {
		Color(String id, String name, String tip, int def) {
			super(id, name, tip, def);
		}

		public int opaque() {
			return 0xFF000000 | value;
		}

		public String hex() {
			return String.format("#%06X", value);
		}

		@Override
		public void set(Integer value) {
			super.set(value & 0xFFFFFF);
		}

		/** Returns null when the text is not a color. */
		public static Integer parse(String text) {
			String hex = text.startsWith("#") ? text.substring(1) : text;
			return hex.matches("[0-9a-fA-F]{6}") ? Integer.parseInt(hex, 16) : null;
		}

		@Override
		public JsonElement save() {
			return new JsonPrimitive(hex());
		}

		@Override
		public void load(JsonElement json) {
			set(parse(json.getAsString()));
		}
	}

	public static final class Text extends Setting<String> {
		Text(String id, String name, String tip, String def) {
			super(id, name, tip, def);
		}

		/** The comma separated entries, trimmed, without empty ones. */
		public List<String> entries() {
			return java.util.Arrays.stream(value.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
		}

		@Override
		public JsonElement save() {
			return new JsonPrimitive(value);
		}

		@Override
		public void load(JsonElement json) {
			value = json.getAsString();
		}
	}
}
