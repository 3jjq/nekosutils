package dev.neko.nekosutils.feature;

import dev.neko.nekosutils.config.Settings;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;

/** Recolors the texture the game uses to tint hurt entities. */
public final class HitColor {
	private static final int VANILLA = 0xB2FF0000;

	private static DynamicTexture texture;

	private HitColor() {
	}

	public static void created(DynamicTexture newTexture) {
		texture = newTexture;
		if (Settings.HIT_COLOR.on()) {
			apply();
		}
	}

	public static void closed(DynamicTexture closed) {
		if (texture == closed) {
			texture = null;
		}
	}

	public static void apply() {
		NativeImage pixels = texture == null ? null : texture.getPixels();
		if (pixels == null) {
			return;
		}
		// The alpha says how much of the entity's own color stays.
		int alpha = Math.round((100 - Settings.HIT_COLOR_STRENGTH.get()) * 2.55F);
		int color = Settings.HIT_COLOR.on() ? alpha << 24 | Settings.HIT_COLOR_COLOR.get() : VANILLA;
		// The upper half is the hurt tint, the lower half is the white flash of creepers and TNT.
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < 16; x++) {
				pixels.setPixel(x, y, color);
			}
		}
		texture.upload();
	}
}
