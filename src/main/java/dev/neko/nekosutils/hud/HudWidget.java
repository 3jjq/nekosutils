package dev.neko.nekosutils.hud;

import dev.neko.nekosutils.config.Setting;
import dev.neko.nekosutils.config.Settings;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

/** A movable HUD part. Its position is an offset from the nearest screen edge or center, so it survives resizing. */
public abstract class HudWidget {
	protected static final Minecraft MC = Minecraft.getInstance();
	public static final int MIN_SCALE = 50;
	public static final int MAX_SCALE = 300;

	public final String id;
	public final String name;
	/** The widget shows while any of these is on. */
	public final List<Setting.Bool> switches;
	private final float defAnchorX;
	private final float defAnchorY;
	private final int defX;
	private final int defY;
	/** 0 is the left or top edge, 0.5 the center, 1 the right or bottom edge. */
	protected float anchorX;
	private float anchorY;
	private int offsetX;
	private int offsetY;
	/** In percent. */
	public int scale;

	protected HudWidget(String id, String name, float anchorX, float anchorY, int offsetX, int offsetY, List<Setting.Bool> switches) {
		this.id = id;
		this.name = name;
		this.switches = switches;
		this.defAnchorX = anchorX;
		this.defAnchorY = anchorY;
		this.defX = offsetX;
		this.defY = offsetY;
		reset();
	}

	public final boolean enabled() {
		return switches.stream().anyMatch(Setting.Bool::on);
	}

	/** Takes the widget off the HUD. It keeps its position for when it is added again. */
	public final void remove() {
		switches.forEach(s -> s.set(false));
		Settings.save();
	}

	/** Prepares the content for this frame. Preview content is used in the editor when there is nothing to show. */
	protected abstract void update(boolean preview);

	protected abstract int contentWidth();

	protected abstract int contentHeight();

	protected abstract void draw(GuiGraphicsExtractor g);

	public final void reset() {
		anchorX = defAnchorX;
		anchorY = defAnchorY;
		offsetX = defX;
		offsetY = defY;
		scale = 100;
	}

	public final int width() {
		return Mth.ceil(contentWidth() * scale / 100F);
	}

	public final int height() {
		return Mth.ceil(contentHeight() * scale / 100F);
	}

	public final int x(int screenWidth) {
		int x = Math.round((screenWidth - width()) * anchorX) + offsetX;
		return Mth.clamp(x, 0, Math.max(0, screenWidth - width()));
	}

	public final int y(int screenHeight) {
		int y = Math.round((screenHeight - height()) * anchorY) + offsetY;
		return Mth.clamp(y, 0, Math.max(0, screenHeight - height()));
	}

	public final void moveTo(int x, int y, int screenWidth, int screenHeight) {
		x = Mth.clamp(x, 0, Math.max(0, screenWidth - width()));
		y = Mth.clamp(y, 0, Math.max(0, screenHeight - height()));
		anchorX = anchor(x + width() / 2F, screenWidth);
		anchorY = anchor(y + height() / 2F, screenHeight);
		offsetX = x - Math.round((screenWidth - width()) * anchorX);
		offsetY = y - Math.round((screenHeight - height()) * anchorY);
	}

	private static float anchor(float center, int size) {
		return center < size / 3F ? 0 : center > size * 2 / 3F ? 1 : 0.5F;
	}

	public final void render(GuiGraphicsExtractor g, boolean preview) {
		update(preview);
		if (contentWidth() == 0) {
			return;
		}
		g.pose().pushMatrix();
		g.pose().translate(x(g.guiWidth()), y(g.guiHeight()));
		g.pose().scale(scale / 100F, scale / 100F);
		draw(g);
		g.pose().popMatrix();
	}

	public JsonElement save() {
		JsonObject json = new JsonObject();
		json.addProperty("anchorX", anchorX);
		json.addProperty("anchorY", anchorY);
		json.addProperty("x", offsetX);
		json.addProperty("y", offsetY);
		json.addProperty("scale", scale);
		return json;
	}

	public void load(JsonElement element) {
		JsonObject json = element.getAsJsonObject();
		float ax = json.get("anchorX").getAsFloat();
		float ay = json.get("anchorY").getAsFloat();
		int x = json.get("x").getAsInt();
		int y = json.get("y").getAsInt();
		int s = json.get("scale").getAsInt();
		anchorX = Mth.clamp(ax, 0, 1);
		anchorY = Mth.clamp(ay, 0, 1);
		offsetX = x;
		offsetY = y;
		scale = Mth.clamp(s, MIN_SCALE, MAX_SCALE);
	}
}
